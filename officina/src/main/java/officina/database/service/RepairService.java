package officina.database.service;

import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Repair;
import officina.database.persistence.repository.RepairRepository;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class RepairService {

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
}
