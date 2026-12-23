package officina.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Vehicle;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class VehicleRepository implements PanacheRepositoryBase<Vehicle, Integer> {

    public Optional<Vehicle> findByLicensePlate(String licensePlate) {
        String query = "SELECT v FROM Vehicle v WHERE v.licensePlate = :licensePlate";
        return find(query, Map.of(
                "licensePlate", licensePlate
        )).firstResultOptional();
    }
}
