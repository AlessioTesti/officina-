package officina.database.service;

import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.repository.OwnerRepository;
import officina.database.persistence.repository.RepairRepository;
import officina.database.persistence.repository.VehicleRepository;

@ApplicationScoped
public class AddRepairService {

    private final OwnerRepository ownerRepository;

    private final VehicleRepository vehicleRepository;

    private final RepairRepository repairRepository;

    public AddRepairService(OwnerRepository ownerRepository, VehicleRepository vehicleRepository, RepairRepository repairRepository) {
        this.ownerRepository = ownerRepository;
        this.vehicleRepository = vehicleRepository;
        this.repairRepository = repairRepository;
    }

    public record AddRepairResult(boolean ok, String errorMessage) {
        public static AddRepairService.AddRepairResult success() {
            return new AddRepairService.AddRepairResult(true, null);
        }

        public static AddRepairService.AddRepairResult error(String message) {
            return new AddRepairService.AddRepairResult(false, message);
        }
    }
}
