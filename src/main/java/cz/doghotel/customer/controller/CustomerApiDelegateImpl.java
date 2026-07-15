package cz.doghotel.customer.controller;

import cz.doghotel.customer.api.server.CustomersApiDelegate;
import cz.doghotel.customer.api.server.model.Customer;
import cz.doghotel.customer.api.server.model.CustomerPage;
import cz.doghotel.customer.api.server.model.CustomerRequest;
import cz.doghotel.customer.mapper.CustomerApiMapper;
import cz.doghotel.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementace delegate rozhraní vygenerovaného z openapi.yaml. Generovaný
 * {@code CustomersApiController} (z artefaktu bc-dh-customer-api) na tuto službu deleguje.
 * Vrstva pouze překládá HTTP ↔ doménu; veškerá logika je v {@link CustomerService}.
 */
@Service
@RequiredArgsConstructor
public class CustomerApiDelegateImpl implements CustomersApiDelegate {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;

    private final CustomerService customerService;
    private final CustomerApiMapper mapper;

    @Override
    public ResponseEntity<Customer> createCustomer(CustomerRequest request) {
        var created = customerService.create(request.getName(), request.getPhone(), request.getNotes());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(created));
    }

    @Override
    public ResponseEntity<Customer> getCustomer(UUID id) {
        return ResponseEntity.ok(mapper.toDto(customerService.get(id)));
    }

    @Override
    public ResponseEntity<CustomerPage> listCustomers(Integer page, Integer size, String search) {
        var result = customerService.list(
            page != null ? page : DEFAULT_PAGE,
            size != null ? size : DEFAULT_SIZE,
            search);
        return ResponseEntity.ok(mapper.toPage(result));
    }

    @Override
    public ResponseEntity<Customer> updateCustomer(UUID id, CustomerRequest request) {
        var updated = customerService.update(id, request.getName(), request.getPhone(), request.getNotes());
        return ResponseEntity.ok(mapper.toDto(updated));
    }

    @Override
    public ResponseEntity<Void> deleteCustomer(UUID id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
