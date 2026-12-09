package com.mahalaxmi.employee.service;

import com.mahalaxmi.employee.exception.DuplicateEmailException;
import com.mahalaxmi.employee.exception.ResourceNotFoundException;
import com.mahalaxmi.employee.model.Employee;
import com.mahalaxmi.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<Employee> getAll(String department) {
        if (department == null || department.isBlank()) {
            return repository.findAll();
        }
        return repository.findByDepartmentIgnoreCase(department);
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + id));
    }

    @Transactional
    public Employee create(Employee employee) {
        if (repository.existsByEmailIgnoreCase(employee.getEmail())) {
            throw new DuplicateEmailException(employee.getEmail());
        }
        employee.setId(null); // the database generates the id
        return repository.save(employee);
    }

    @Transactional
    public Employee update(Long id, Employee changes) {
        Employee existing = getById(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(changes.getEmail(), id)) {
            throw new DuplicateEmailException(changes.getEmail());
        }
        existing.setFirstName(changes.getFirstName());
        existing.setLastName(changes.getLastName());
        existing.setEmail(changes.getEmail());
        existing.setDepartment(changes.getDepartment());
        existing.setSalary(changes.getSalary());
        existing.setJoiningDate(changes.getJoiningDate());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Employee existing = getById(id);
        repository.delete(existing);
    }
}
