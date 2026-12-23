package officina.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Owner;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

    public Optional<Owner> findByNameAndPhone(String firstName, String lastName, String phone) {
        String query = "SELECT o FROM Owner o WHERE o.firstName = :firstName AND o.lastName = :lastName AND o.phone = :phone";
        return find(query, Map.of(
                "firstName", firstName,
                "lastName", lastName,
                "phone", phone
        )).firstResultOptional();
    }
}
