package cz.doghotel.customer.service;

import cz.doghotel.customer.domain.Customer;
import cz.doghotel.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    CustomerRepository customerRepository;

    @InjectMocks
    CustomerService customerService;

    @Test
    void create_savesNewCustomerWithGivenData() {
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer result = customerService.create("Alice", "+420111", "pozn");

        ArgumentCaptor<Customer> saved = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Alice");
        assertThat(saved.getValue().getPhone()).isEqualTo("+420111");
        assertThat(result.getNotes()).isEqualTo("pozn");
    }

    @Test
    void get_returnsCustomer_whenExists() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.create("Bob", "+420222", null);
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        assertThat(customerService.get(id)).isSameAs(customer);
    }

    @Test
    void get_throwsNotFound_whenMissingOrSoftDeleted() {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.get(id))
            .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void list_withoutSearch_usesFindAll() {
        Page<Customer> page = new PageImpl<>(List.of(Customer.create("A", "1", null)));
        when(customerRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<Customer> result = customerService.list(0, 20, "   ");

        assertThat(result).isSameAs(page);
        verify(customerRepository).findAll(any(Pageable.class));
        verify(customerRepository, never()).search(anyString(), any(Pageable.class));
    }

    @Test
    void list_withSearch_trimsAndDelegatesToSearch() {
        Page<Customer> page = new PageImpl<>(List.of());
        when(customerRepository.search(anyString(), any(Pageable.class))).thenReturn(page);

        customerService.list(1, 10, "  ali  ");

        ArgumentCaptor<String> query = ArgumentCaptor.forClass(String.class);
        verify(customerRepository).search(query.capture(), any(Pageable.class));
        assertThat(query.getValue()).isEqualTo("ali");
    }

    @Test
    void update_modifiesExistingCustomer() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.create("Old", "111", "n");
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        Customer result = customerService.update(id, "New", "222", "nn");

        assertThat(result.getName()).isEqualTo("New");
        assertThat(result.getPhone()).isEqualTo("222");
        assertThat(result.getNotes()).isEqualTo("nn");
    }

    @Test
    void delete_setsDeletedFlagAndDoesNotHardDelete() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.create("Del", "111", null);
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        customerService.delete(id);

        assertThat(customer.getDeletedAt()).isNotNull();
        verify(customerRepository, never()).delete(any(Customer.class));
    }
}
