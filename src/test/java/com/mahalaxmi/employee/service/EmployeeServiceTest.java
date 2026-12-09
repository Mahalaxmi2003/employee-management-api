package com.mahalaxmi.employee.service;

import com.mahalaxmi.employee.exception.DuplicateEmailException;
import com.mahalaxmi.employee.exception.ResourceNotFoundException;
import com.mahalaxmi.employee.model.Employee;
import com.mahalaxmi.employee.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    private Employee sampleEmployee() {
        return new Employee("Anita", "Sharma", "anita@example.com", "IT",
                new BigDecimal("50000"), LocalDate.of(2024, 7, 1));
    }

    @Test
    void getAllWithoutDepartmentReturnsEveryone() {
        when(repository.findAll()).thenReturn(List.of(sampleEmployee()));

        assertThat(service.getAll(null)).hasSize(1);
        verify(repository).findAll();
    }

    @Test
    void getAllWithDepartmentFiltersByDepartment() {
        when(repository.findByDepartmentIgnoreCase("it")).thenReturn(List.of(sampleEmployee()));

        assertThat(service.getAll("it")).extracting(Employee::getDepartment).containsExactly("IT");
    }

    @Test
    void getByIdThrowsWhenEmployeeIsMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createSavesNewEmployee() {
        Employee input = sampleEmployee();
        when(repository.existsByEmailIgnoreCase("anita@example.com")).thenReturn(false);
        when(repository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });

        Employee saved = service.create(input);

        assertThat(saved.getId()).isEqualTo(1L);
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("anita@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(sampleEmployee()))
                .isInstanceOf(DuplicateEmailException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void updateChangesExistingEmployee() {
        Employee existing = sampleEmployee();
        existing.setId(1L);
        Employee changes = sampleEmployee();
        changes.setDepartment("Finance");
        changes.setSalary(new BigDecimal("60000"));

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmailIgnoreCaseAndIdNot("anita@example.com", 1L)).thenReturn(false);
        when(repository.save(existing)).thenReturn(existing);

        Employee updated = service.update(1L, changes);

        assertThat(updated.getDepartment()).isEqualTo("Finance");
        assertThat(updated.getSalary()).isEqualByComparingTo("60000");
    }

    @Test
    void deleteRemovesExistingEmployee() {
        Employee existing = sampleEmployee();
        existing.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }
}
