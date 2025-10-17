package com.reliaquest.api.controller;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeCreateRequest;
import com.reliaquest.api.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<Employee, EmployeeCreateRequest>  {

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    private EmployeeService service;

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.debug("GET /employee");
        return ResponseEntity.ok(service.getAllEmployees());
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        log.debug("GET /employee/search/{}", searchString);
        return ResponseEntity.ok(service.getEmployeesByNameSearch(searchString));
    }

    @Override
    public ResponseEntity getEmployeeById(String id) {
        log.debug("GET /employee/{}", id);
        return ResponseEntity.ok(service.getEmployeeById(id));
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.debug("GET /employee/highestSalary");
        return ResponseEntity.ok(service.getHighestSalaryOfEmployees());
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.debug("GET /employee/top10");
        return ResponseEntity.ok(service.getTop10HighestEarningEmployeeNames());
    }

    @Override
    public ResponseEntity<Employee> createEmployee(@RequestBody EmployeeCreateRequest employee) {
        log.debug("POST /employee - create: {}", employee);
        return ResponseEntity.ok(service.createEmployee(employee));
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String name) {
        log.debug("DELETE /employee/{}", name);
        return ResponseEntity.ok(service.deleteEmployeeById(name));
    }
}