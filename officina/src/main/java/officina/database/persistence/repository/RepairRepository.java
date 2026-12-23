package officina.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Repair;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class RepairRepository implements PanacheRepositoryBase<Repair, Integer> {

    public List<Repair> findPresent() {
        String query = "SELECT r FROM Repair r WHERE r.pickedUpAt IS NULL";
        return find(query).list();
    }

    public Optional<Repair> findPresentByLicensePlate(String licensePlate) {
        String query = "SELECT r FROM Repair r WHERE r.vehicle.licensePlate = :licensePlate AND r.pickedUpAt IS NULL";
        return find(query, Map.of(
                "licensePlate", licensePlate
        )).firstResultOptional();
    }

    public List<Repair> findByLicensePlate(String licensePlate) {
        String query = "SELECT r FROM Repair r WHERE r.vehicle.licensePlate = :licensePlate ORDER BY r.arrivedAt";
        return find(query, Map.of(
                "licensePlate", licensePlate
        )).list();
    }
}
