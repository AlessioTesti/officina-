package officina.database.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import officina.database.persistence.entity.Repair;
import officina.database.persistence.repository.RepairRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RepairService {

    private final List<String> statuses = List.of("arrived", "accepted", "inspected", "in_progress", "ready", "picked_up");

    private final RepairRepository repairRepository;

    public RepairService(RepairRepository repairRepository) {
        this.repairRepository = repairRepository;
    }

    public List<Repair> findPresent() {
        return repairRepository.findPresent();
    }

    public List<Repair> findByLicensePlate(String licensePlate) {
        return repairRepository.findByLicensePlate(licensePlate.strip().toUpperCase());
    }

    public List<Repair> findByDay(LocalDate day) {
        return repairRepository.findByDay(day);
    }

    @Transactional
    public UpdateStatusResult updateStatus(String licensePlate, String newStatus) {
        if (licensePlate == null || licensePlate.isBlank()) {
            return UpdateStatusResult.error("License plate is required.");
        }

        if (newStatus == null || !statuses.contains(newStatus)) {
            return UpdateStatusResult.error("Status must be one of: " + String.join(", ", statuses) + ".");
        }

        Optional<Repair> optionalRepair = repairRepository.findPresentByLicensePlate(licensePlate.strip().toUpperCase());
        if (optionalRepair.isEmpty()) {
            return UpdateStatusResult.error("Vehicle is not in the workshop.");
        }

        Repair repair = optionalRepair.get();
        String nextStatus = statuses.get(statuses.indexOf(repair.getStatus()) + 1);
        if (!nextStatus.equals(newStatus)) {
            return UpdateStatusResult.error("Next status must be " + nextStatus + ".");
        }

        repair.setStatus(newStatus);
        if (newStatus.equals("in_progress")) {
            repair.setWorkStartedAt(LocalDateTime.now());
        }
        if (newStatus.equals("ready")) {
            repair.setWorkEndedAt(LocalDateTime.now());
        }
        if (newStatus.equals("picked_up")) {
            repair.setPickedUpAt(LocalDateTime.now());
        }

        return UpdateStatusResult.success();
    }

    public record UpdateStatusResult(boolean ok, String errorMessage) {
        public static RepairService.UpdateStatusResult success() {
            return new RepairService.UpdateStatusResult(true, null);
        }

        public static RepairService.UpdateStatusResult error(String message) {
            return new RepairService.UpdateStatusResult(false, message);
        }
    }
}
