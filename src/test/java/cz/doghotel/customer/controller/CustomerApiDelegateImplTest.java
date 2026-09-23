package cz.doghotel.customer.controller;

import cz.doghotel.customer.api.server.model.CustomerPage;
import cz.doghotel.customer.api.server.model.CustomerRequest;
import cz.doghotel.customer.domain.Customer;
import cz.doghotel.customer.mapper.CustomerApiMapper;
import cz.doghotel.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerApiDelegateImplTest {

    @Mock
    CustomerService customerService;

    @Mock
    CustomerApiMapper mapper;

    @InjectMocks
    CustomerApiDelegateImpl delegate;

    @Test
    void createCustomer_returns201WithMappedBody() {
        CustomerRequest request = new CustomerRequest("Alice", "+420111");
        Customer entity = Customer.builder().name("Alice").phone("+420111").build();
        var dto = new cz.doghotel.customer.api.server.model.Customer(
            UUID.randomUUID(), "Alice", "+420111", OffsetDateTime.now(), OffsetDateTime.now());
        when(customerService.create("Alice", "+420111", null)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ResponseEntity<cz.doghotel.customer.api.server.model.Customer> response = delegate.createCustomer(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isSameAs(dto);
    }

    @Test
    void deleteCustomer_returns204AndDelegatesToService() {
        UUID id = UUID.randomUUID();

        ResponseEntity<Void> response = delegate.deleteCustomer(id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(customerService).delete(id);
    }

    @Test
    void listCustomers_appliesDefaultPagingWhenNull() {
        Page<Customer> page = new PageImpl<>(List.of());
        when(customerService.list(0, 20, null)).thenReturn(page);
        when(mapper.toPage(page)).thenReturn(new CustomerPage());

        delegate.listCustomers(null, null, null);

        verify(customerService).list(0, 20, null);
    }
}
