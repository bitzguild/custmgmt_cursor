package com.custmgmt.controller;

import com.custmgmt.dto.CustomerResponse;
import com.custmgmt.exception.CustomerNotFoundException;
import com.custmgmt.model.MembershipTier;
import com.custmgmt.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createCustomer_returnsCreatedCustomer() throws Exception {
        UUID id = UUID.randomUUID();
        CustomerResponse response = new CustomerResponse(
                id,
                "Jane Doe",
                "jane.doe@example.com",
                new BigDecimal("2500"),
                LocalDate.of(2026, 1, 15),
                MembershipTier.GOLD
        );

        when(customerService.createCustomer(any())).thenReturn(response);

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Doe",
                                  "email": "jane.doe@example.com",
                                  "annualSpend": 2500,
                                  "lastPurchaseDate": "2026-01-15"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.tier").value("GOLD"));
    }

    @Test
    void createCustomer_rejectsIdFieldInRequestBody() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": "11111111-1111-1111-1111-111111111111",
                                  "name": "Jane Doe",
                                  "email": "jane.doe@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body must not include an id field"));
    }

    @Test
    void createCustomer_rejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Doe",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("email")));
    }

    @Test
    void createCustomer_rejectsMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "annualSpend": 100
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCustomerById_returnsCustomer() throws Exception {
        UUID id = UUID.randomUUID();
        CustomerResponse response = new CustomerResponse(
                id,
                "Jane Doe",
                "jane.doe@example.com",
                null,
                null,
                MembershipTier.SILVER
        );

        when(customerService.getCustomerById(id)).thenReturn(response);

        mockMvc.perform(get("/customers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.tier").value("SILVER"));
    }

    @Test
    void getCustomerById_returnsNotFoundWhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerService.getCustomerById(id))
                .thenThrow(new CustomerNotFoundException("Customer not found with id: " + id));

        mockMvc.perform(get("/customers/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchCustomers_byName_returnsCustomer() throws Exception {
        CustomerResponse response = new CustomerResponse(
                UUID.randomUUID(),
                "Jane Doe",
                "jane.doe@example.com",
                null,
                null,
                MembershipTier.SILVER
        );

        when(customerService.getCustomerByName("Jane Doe")).thenReturn(response);

        mockMvc.perform(get("/customers").param("name", "Jane Doe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"));
    }

    @Test
    void searchCustomers_byEmail_returnsCustomer() throws Exception {
        CustomerResponse response = new CustomerResponse(
                UUID.randomUUID(),
                "Jane Doe",
                "jane.doe@example.com",
                null,
                null,
                MembershipTier.SILVER
        );

        when(customerService.getCustomerByEmail("jane.doe@example.com")).thenReturn(response);

        mockMvc.perform(get("/customers").param("email", "jane.doe@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Doe"));
    }

    @Test
    void searchCustomers_requiresQueryParameter() throws Exception {
        mockMvc.perform(get("/customers"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateCustomer_returnsUpdatedCustomer() throws Exception {
        UUID id = UUID.randomUUID();
        CustomerResponse response = new CustomerResponse(
                id,
                "Jane Updated",
                "jane.updated@example.com",
                new BigDecimal("3000"),
                LocalDate.of(2026, 2, 1),
                MembershipTier.GOLD
        );

        when(customerService.updateCustomer(eq(id), any())).thenReturn(response);

        mockMvc.perform(put("/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Updated",
                                  "email": "jane.updated@example.com",
                                  "annualSpend": 3000,
                                  "lastPurchaseDate": "2026-02-01"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Updated"));
    }

    @Test
    void deleteCustomer_returnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(customerService).deleteCustomer(id);

        mockMvc.perform(delete("/customers/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCustomer_returnsNotFoundWhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new CustomerNotFoundException("Customer not found with id: " + id))
                .when(customerService).deleteCustomer(id);

        mockMvc.perform(delete("/customers/{id}", id))
                .andExpect(status().isNotFound());
    }
}
