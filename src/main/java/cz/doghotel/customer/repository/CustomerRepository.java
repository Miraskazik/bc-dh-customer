package cz.doghotel.customer.repository;

import cz.doghotel.customer.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

/**
 * Smazané záznamy (deletedAt != null) jsou globálně odfiltrované přes
 * {@code @SQLRestriction} na entitě, takže {@code findAll} i {@link #search}
 * vrací jen aktivní zákazníky.
 */
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    @Query("""
        select c from Customer c
        where lower(c.name) like lower(concat('%', :q, '%'))
           or lower(c.phone) like lower(concat('%', :q, '%'))
        """)
    Page<Customer> search(@Param("q") String q, Pageable pageable);
}
