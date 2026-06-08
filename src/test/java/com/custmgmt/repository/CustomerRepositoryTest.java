package com.custmgmt.repository;

import com.custmgmt.model.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void saveAndFindById_persistsCustomer() {
        Customer customer = new Customer(
                UUID.randomUUID(),
                "Repo User",
                "repo.user@example.com",
                new BigDecimal("1200"),
                LocalDate.of(2026, 1, 1)
        );

        customerRepository.save(customer);

        Optional<Customer> found = customerRepository.findById(customer.getId());
        assertTrue(found.isPresent());
        assertEquals("Repo User", found.get().getName());
    }

    @Test
    void findByEmail_returnsMatchingCustomer() {
        Customer customer = new Customer(
                UUID.randomUUID(),
                "Email User",
                "email.user@example.com",
                null,
                null
        );
        customerRepository.save(customer);

        Optional<Customer> found = customerRepository.findByEmail("email.user@example.com");

        assertTrue(found.isPresent());
        assertEquals(customer.getId(), found.get().getId());
    }

    @Test
    void findByName_returnsMatchingCustomers() {
        Customer customer = new Customer(
                UUID.randomUUID(),
                "Shared Name",
                "shared.one@example.com",
                null,
                null
        );
        customerRepository.save(customer);

        List<Customer> found = customerRepository.findByName("Shared Name");

        assertEquals(1, found.size());
        assertEquals("shared.one@example.com", found.getFirst().getEmail());
    }
}
