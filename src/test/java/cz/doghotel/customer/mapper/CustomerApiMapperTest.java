package cz.doghotel.customer.mapper;

import cz.doghotel.customer.domain.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Testuje MapStruct impl vygenerovanou při kompilaci ({@code CustomerApiMapperImpl}). */
class CustomerApiMapperTest {

    private final CustomerApiMapper mapper = new CustomerApiMapperImpl();

    @Test
    void toDto_mapsAllFields() {
        Customer entity = Customer.builder().name("Alice").phone("+420111").notes("pozn").build();

        var dto = mapper.toDto(entity);

        assertThat(dto.getName()).isEqualTo("Alice");
        assertThat(dto.getPhone()).isEqualTo("+420111");
        assertThat(dto.getNotes()).isEqualTo("pozn");
    }

    @Test
    void toPage_copiesContentAndPagingMetadata() {
        Page<Customer> page = new PageImpl<>(
            List.of(Customer.builder().name("A").phone("1").build(),
                Customer.builder().name("B").phone("2").build()),
            PageRequest.of(2, 5), 42);

        var dto = mapper.toPage(page);

        assertThat(dto.getContent()).hasSize(2);
        assertThat(dto.getPage()).isEqualTo(2);
        assertThat(dto.getSize()).isEqualTo(5);
        assertThat(dto.getTotalElements()).isEqualTo(42);
        assertThat(dto.getTotalPages()).isEqualTo(9);
    }
}
