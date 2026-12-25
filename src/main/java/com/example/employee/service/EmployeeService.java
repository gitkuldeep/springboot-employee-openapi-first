package com.example.employee.service;

import com.example.employee.entity.Employee;
import com.example.employee.exception.ApiException;
import com.example.employee.generated.model.EmployeeRequest;
import com.example.employee.generated.model.EmployeeResponse;
import com.example.employee.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class EmployeeService {
    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        if (repository.existsByEmail(normalizeEmail(request))) {
            throw duplicateEmail();
        }
        Employee employee = new Employee();
        apply(employee, request);
        return toResponse(repository.saveAndFlush(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        return toResponse(find(id));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = find(id);
        if (repository.existsByEmailAndIdNot(normalizeEmail(request), id)) {
            throw duplicateEmail();
        }
        apply(employee, request);
        return toResponse(repository.saveAndFlush(employee));
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Employee find(Long id) {
        if (id == null || id < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ID must be positive");
        }
        return repository.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Employee not found: " + id));
    }

    private ApiException duplicateEmail() {
        return new ApiException(HttpStatus.CONFLICT, "Email already exists");
    }

    private String normalizeEmail(EmployeeRequest request) {
        return request.getEmail().toLowerCase(Locale.ROOT);
    }

    private void apply(Employee employee, EmployeeRequest request) {
        // The generator may not implement JSON Schema multipleOf as Bean Validation.
        // Enforce exact cents so that storage never silently rounds salary.
        try {
            employee.setSalary(request.getSalary().setScale(2, RoundingMode.UNNECESSARY));
        } catch (ArithmeticException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Salary must be a multiple of 0.01");
        }
        employee.setName(request.getName());
        employee.setEmail(normalizeEmail(request));
        employee.setDepartment(request.getDepartment());
    }

    private EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setDepartment(employee.getDepartment());
        response.setSalary(employee.getSalary());
        return response;
    }
}
