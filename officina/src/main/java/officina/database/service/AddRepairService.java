package officina.database.service;

import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Owner;
import officina.database.persistence.entity.Vehicle;
import officina.database.persistence.repository.OwnerRepository;
import officina.database.persistence.repository.RepairRepository;
import officina.database.persistence.repository.VehicleRepository;

import java.util.Optional;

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

    private Owner findOrCreateOwner(String firstName, String lastName, String phone) {
        Optional<Owner> optionalOwner = ownerRepository.findByNameAndPhone(firstName, lastName, phone);
        if (optionalOwner.isPresent()) {
            return optionalOwner.get();
        }

        Owner owner = new Owner();
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setPhone(phone);
        ownerRepository.persist(owner);
        return owner;
    }

    private Vehicle findOrCreateVehicle(String licensePlate, Owner owner) {
        Optional<Vehicle> optionalVehicle = vehicleRepository.findByLicensePlate(licensePlate);
        if (optionalVehicle.isPresent()) {
            Vehicle vehicle = optionalVehicle.get();
            vehicle.setOwner(owner);
            return vehicle;
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(licensePlate);
        vehicle.setOwner(owner);
        vehicleRepository.persist(vehicle);
        return vehicle;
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
