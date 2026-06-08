package com.custmgmt.exception;

import com.custmgmt.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void handleCustomerNotFound_returnsNotFoundResponse() {
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleCustomerNotFound(
                new CustomerNotFoundException("Customer not found")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Customer not found", response.getBody().getMessage());
    }

    @Test
    void handleInvalidRequest_returnsBadRequestResponse() {
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleInvalidRequest(
                new InvalidRequestException("email is required")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("email is required", response.getBody().getMessage());
    }

    @Test
    void handleValidationException_returnsFieldErrors() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "customerRequest");
        bindingResult.addError(new FieldError("customerRequest", "email", "email must be a valid email address"));

        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                null,
                bindingResult
        );

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().getDetails().isEmpty());
        assertEquals("email: email must be a valid email address", response.getBody().getDetails().getFirst());
    }
}
