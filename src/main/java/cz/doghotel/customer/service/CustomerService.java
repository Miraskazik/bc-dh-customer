package cz.doghotel.customer.service;

import cz.doghotel.customer.domain.Customer;
import cz.doghotel.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Customer create(String name, String phone, String notes) {
        return customerRepository.save(Customer.builder()
            .name(name)
            .phone(phone)
            .notes(notes)
            .build());
    }

    @Transactional(readOnly = true)
    public Customer get(UUID id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<Customer> list(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        if (StringUtils.hasText(search)) {
            String q = search.trim();
            return customerRepository.findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(q, q, pageable);
        }
        return customerRepository.findAll(pageable);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Customer update(UUID id, String name, String phone, String notes) {
        Customer customer = get(id);
        customer.updateDetails(name, phone, notes);
        return customerRepository.save(customer);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void delete(UUID id) {
        Customer customer = get(id); // hodí 404, pokud neexistuje nebo už je smazaný
        customer.markDeleted();      // soft delete — řádek v DB zůstává
        customerRepository.save(customer);
    }
}
