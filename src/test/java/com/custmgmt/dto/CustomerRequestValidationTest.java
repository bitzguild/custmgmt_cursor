package com.custmgmt.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void validRequest_hasNoViolations() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Jane Doe");
        request.setEmail("jane.doe@example.com");
        request.setAnnualSpend(new BigDecimal("100"));

        Set<ConstraintViolation<CustomerRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void missingName_isRejected() {
        CustomerRequest request = new CustomerRequest();
        request.setEmail("jane.doe@example.com");

        Set<ConstraintViolation<CustomerRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void missingEmail_isRejected() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Jane Doe");

        Set<ConstraintViolation<CustomerRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void invalidEmailFormat_isRejected() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Jane Doe");
        request.setEmail("invalid-email");

        Set<ConstraintViolation<CustomerRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void negativeAnnualSpend_isRejected() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Jane Doe");
        request.setEmail("jane.doe@example.com");
        request.setAnnualSpend(new BigDecimal("-1"));

        Set<ConstraintViolation<CustomerRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("annualSpend")));
    }
}
