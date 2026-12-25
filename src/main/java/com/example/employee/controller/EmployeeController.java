package com.example.employee.controller;

import com.example.employee.generated.api.EmployeesApi;
import com.example.employee.generated.model.EmployeeRequest;
import com.example.employee.generated.model.EmployeeResponse;
import com.example.employee.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// Routes, parameter annotations, validation and OpenAPI annotations
// are defined on the generated interface. Do not duplicate the mappings here.
@RestController
public class EmployeeController implements EmployeesApi {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<EmployeeResponse> createEmployee(EmployeeRequest employeeRequest) {
        EmployeeResponse employee = service.create(employeeRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(employee.getId()).toUri();
        return ResponseEntity.created(location).body(employee);
    }

    @Override
    public ResponseEntity<List<EmployeeResponse>> listEmployees() {
        return ResponseEntity.ok(service.list());
    }

    @Override
    public ResponseEntity<EmployeeResponse> getEmployee(Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @Override
    public ResponseEntity<EmployeeResponse> updateEmployee(Long id, EmployeeRequest employeeRequest) {
        return ResponseEntity.ok(service.update(id, employeeRequest));
    }

    @Override
    public ResponseEntity<Void> deleteEmployee(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
