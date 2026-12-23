package officina.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Repair;

@ApplicationScoped
public class RepairRepository implements PanacheRepositoryBase<Repair, Integer> {
}
