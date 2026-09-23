package cz.doghotel.customer.repository;

import cz.doghotel.customer.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Jen vestavěné metody {@link JpaRepository} a odvozené dotazy (derived queries), žádné
 * ručně psané JPQL. Smazané záznamy (deletedAt != null) jsou globálně odfiltrované přes
 * {@code @SQLRestriction} na entitě, takže všechny dotazy vrací jen aktivní zákazníky.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    /** Case-insensitive „contains" hledání v jméně nebo telefonu. */
    Page<Customer> findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(
        String name, String phone, Pageable pageable);
}
