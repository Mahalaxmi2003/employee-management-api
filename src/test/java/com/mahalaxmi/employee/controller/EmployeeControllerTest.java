package com.mahalaxmi.employee.controller;

import com.mahalaxmi.employee.exception.ResourceNotFoundException;
import com.mahalaxmi.employee.model.Employee;
import com.mahalaxmi.employee.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService service;

    private static final String VALID_JSON = """
            {
              "firstName": "Anita",
              "lastName": "Sharma",
              "email": "anita@example.com",
              "department": "IT",
              "salary": 50000,
              "joiningDate": "2024-07-01"
            }
            """;

    @Test
    void createReturns201WithLocationHeader() throws Exception {
        Employee saved = new Employee("Anita", "Sharma", "anita@example.com", "IT",
                new BigDecimal("50000"), LocalDate.of(2024, 7, 1));
        saved.setId(1L);
        when(service.create(any(Employee.class))).thenReturn(saved);

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/employees/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("anita@example.com"));
    }

    @Test
    void createWithMissingFieldsReturns400() throws Exception {
        String invalid = """
                { "firstName": "", "email": "not-an-email", "salary": -5 }
                """;

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be valid"))
                .andExpect(jsonPath("$.fieldErrors.salary").value("Salary must be greater than 0"));
    }

    @Test
    void getMissingEmployeeReturns404() throws Exception {
        when(service.getById(42L)).thenThrow(new ResourceNotFoundException("Employee not found with id 42"));

        mockMvc.perform(get("/api/employees/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id 42"));
    }
}
