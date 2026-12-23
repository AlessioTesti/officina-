package officina.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Owner;

@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {
}
