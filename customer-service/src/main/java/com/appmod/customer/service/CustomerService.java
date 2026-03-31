package com.appmod.customer.service;

import com.appmod.customer.entity.Customer;
import com.appmod.customer.repository.CustomerRepository;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UnitOfWork unitOfWork;

    public Try<Customer> updateCustomer(Customer customer) {
        return Try.of(() -> unitOfWork.execute(() -> {
            customerRepository.save(customer);
            return customer;
        }));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }
}
