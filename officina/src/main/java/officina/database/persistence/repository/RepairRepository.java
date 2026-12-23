package officina.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Repair;

import java.util.List;

@ApplicationScoped
public class RepairRepository implements PanacheRepositoryBase<Repair, Integer> {

    public List<Repair> findPresent() {
        String query = "SELECT r FROM Repair r WHERE r.pickedUpAt IS NULL";
        return find(query).list();
    }
}
