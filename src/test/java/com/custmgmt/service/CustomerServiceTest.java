package com.custmgmt.service;

import com.custmgmt.dto.CustomerRequest;
import com.custmgmt.dto.CustomerResponse;
import com.custmgmt.exception.CustomerNotFoundException;
import com.custmgmt.model.Customer;
import com.custmgmt.model.MembershipTier;
import com.custmgmt.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TierCalculationService tierCalculationService;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomer_persistsCustomerAndReturnsResponseWithTier() {
        CustomerRequest request = buildRequest("Alice", "alice@example.com", new BigDecimal("1500"), LocalDate.now());
        Customer savedCustomer = new Customer(UUID.randomUUID(), request.getName(), request.getEmail(),
                request.getAnnualSpend(), request.getLastPurchaseDate());

        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);
        when(tierCalculationService.calculateTier(request.getAnnualSpend(), request.getLastPurchaseDate()))
                .thenReturn(MembershipTier.GOLD);

        CustomerResponse response = customerService.createCustomer(request);

        assertNotNull(response.getId());
        assertEquals(MembershipTier.GOLD, response.getTier());

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());
        assertEquals("Alice", customerCaptor.getValue().getName());
    }

    @Test
    void getCustomerById_returnsCustomerWithCalculatedTier() {
        UUID id = UUID.randomUUID();
        Customer customer = new Customer(id, "Bob", "bob@example.com", new BigDecimal("500"), LocalDate.now());

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(tierCalculationService.calculateTier(customer.getAnnualSpend(), customer.getLastPurchaseDate()))
                .thenReturn(MembershipTier.SILVER);

        CustomerResponse response = customerService.getCustomerById(id);

        assertEquals(id, response.getId());
        assertEquals(MembershipTier.SILVER, response.getTier());
    }

    @Test
    void getCustomerById_throwsWhenCustomerMissing() {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomerById(id));
    }

    @Test
    void getCustomerByName_returnsFirstMatchingCustomer() {
        Customer customer = new Customer(UUID.randomUUID(), "Carol", "carol@example.com", null, null);

        when(customerRepository.findByName("Carol")).thenReturn(List.of(customer));
        when(tierCalculationService.calculateTier(null, null)).thenReturn(MembershipTier.SILVER);

        CustomerResponse response = customerService.getCustomerByName("Carol");

        assertEquals("Carol", response.getName());
    }

    @Test
    void getCustomerByEmail_returnsMatchingCustomer() {
        Customer customer = new Customer(UUID.randomUUID(), "Dan", "dan@example.com", null, null);

        when(customerRepository.findByEmail("dan@example.com")).thenReturn(Optional.of(customer));
        when(tierCalculationService.calculateTier(null, null)).thenReturn(MembershipTier.SILVER);

        CustomerResponse response = customerService.getCustomerByEmail("dan@example.com");

        assertEquals("dan@example.com", response.getEmail());
    }

    @Test
    void updateCustomer_updatesFieldsAndReturnsResponse() {
        UUID id = UUID.randomUUID();
        Customer existing = new Customer(id, "Eve", "eve@example.com", new BigDecimal("100"), LocalDate.now());
        CustomerRequest request = buildRequest("Eve Updated", "eve.updated@example.com", new BigDecimal("2000"), LocalDate.now());

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(customerRepository.save(existing)).thenReturn(existing);
        when(tierCalculationService.calculateTier(request.getAnnualSpend(), request.getLastPurchaseDate()))
                .thenReturn(MembershipTier.GOLD);

        CustomerResponse response = customerService.updateCustomer(id, request);

        assertEquals("Eve Updated", response.getName());
        assertEquals("eve.updated@example.com", response.getEmail());
        assertEquals(MembershipTier.GOLD, response.getTier());
    }

    @Test
    void deleteCustomer_removesCustomerWhenPresent() {
        UUID id = UUID.randomUUID();
        when(customerRepository.existsById(id)).thenReturn(true);

        customerService.deleteCustomer(id);

        verify(customerRepository).deleteById(id);
    }

    @Test
    void deleteCustomer_throwsWhenCustomerMissing() {
        UUID id = UUID.randomUUID();
        when(customerRepository.existsById(id)).thenReturn(false);

        assertThrows(CustomerNotFoundException.class, () -> customerService.deleteCustomer(id));
    }

    private CustomerRequest buildRequest(String name, String email, BigDecimal annualSpend, LocalDate lastPurchaseDate) {
        CustomerRequest request = new CustomerRequest();
        request.setName(name);
        request.setEmail(email);
        request.setAnnualSpend(annualSpend);
        request.setLastPurchaseDate(lastPurchaseDate);
        return request;
    }
}
