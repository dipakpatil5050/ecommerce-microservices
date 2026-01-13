package com.deeptech.ecommerce.customer;

import com.deeptech.ecommerce.exception.CustomerNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    private final CustomerMapper mapper;

    public String createCustomer(@Valid CustomerRequest request) {
        var customer = repository.save(mapper.toCustomer(request));
        return customer.getId();
    }

    public Void updateCustomer(@Valid CustomerRequest request) {
        var customer = repository.findById(request.id()).orElseThrow(()-> new CustomerNotFoundException(String.format("Cannot update customer::Customer with id %s not found", request.id())));

        mergerCustomer(customer, request);
        repository.save(customer);

        return null;
    }

    private void mergerCustomer(Customer customer, CustomerRequest request) {
        if (StringUtils.isBlank(customer.getFirstName())) {
            customer.setFirstName(request.firstName());
        }
        if (StringUtils.isBlank(customer.getLastName())) {
            customer.setLastName(request.lastName());
        }
        if (StringUtils.isBlank(customer.getEmail())) {
            customer.setEmail(request.email());
        }
        if (request.address() != null) {
            customer.setAddress(request.address());
        }
    }

    public List<CustomerResponse> findAllCustomer() {
        return repository.findAll()
                .stream()
                .map(mapper::fromCustomer)
                .collect(Collectors.toList());
    }

    public CustomerResponse existById(String customerId) {
    return repository.findById(customerId)
            .map(mapper::fromCustomer).orElseThrow(()-> new CustomerNotFoundException(""));
    }

    public void deleteCustomer(String customerId) {
        repository.deleteById(customerId);
    }
}
