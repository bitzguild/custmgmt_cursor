package com.custmgmt.controller;

import com.custmgmt.dto.CustomerRequest;
import com.custmgmt.dto.CustomerResponse;
import com.custmgmt.exception.InvalidRequestException;
import com.custmgmt.service.CustomerService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public CustomerController(CustomerService customerService,
                              ObjectMapper objectMapper,
                              Validator validator) {
        this.customerService = customerService;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody JsonNode requestBody) {
        rejectIdFieldOnCreate(requestBody);
        CustomerRequest request = objectMapper.convertValue(requestBody, CustomerRequest.class);
        validateRequest(request);
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomerById(@PathVariable UUID id) {
        return customerService.getCustomerById(id);
    }

    @GetMapping
    public CustomerResponse searchCustomers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email) {
        if (name != null && email != null) {
            throw new InvalidRequestException("Provide either name or email, but not both");
        }
        if (name != null) {
            return customerService.getCustomerByName(name);
        }
        if (email != null) {
            return customerService.getCustomerByEmail(email);
        }
        throw new InvalidRequestException("A search query parameter is required: name or email");
    }

    @PutMapping("/{id}")
    public CustomerResponse updateCustomer(@PathVariable UUID id, @Valid @RequestBody CustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    private void rejectIdFieldOnCreate(JsonNode requestBody) {
        if (requestBody != null && requestBody.has("id")) {
            throw new InvalidRequestException("Request body must not include an id field");
        }
    }

    private void validateRequest(CustomerRequest request) {
        Set<ConstraintViolation<CustomerRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .collect(Collectors.joining(", "));
            throw new InvalidRequestException(message);
        }
    }
}
