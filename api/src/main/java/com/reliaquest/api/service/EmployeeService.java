package com.reliaquest.api.service;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeCreateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    @Autowired
    private MockEmployeeClient client;

    public List<Employee> getAllEmployees() {
        return client.getAllEmployees();
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        if(searchString == null || searchString.isBlank()){
            return Collections.emptyList();
        }

        String search = searchString.trim().toLowerCase();

        return client.getAllEmployees().stream()
                .filter(e -> e.getEmployee_name() != null &&
                        e.getEmployee_name().toLowerCase().contains(search))
                .collect(Collectors.toList());
    }

    public Employee getEmployeeById(String id) {
        return client.getEmployeeById(id);
    }

    public Integer getHighestSalaryOfEmployees() {
        Integer maxSalary = 0;
        for(Employee emp : client.getAllEmployees()){
            if(emp.getEmployee_salary() != null && maxSalary < emp.getEmployee_salary()){
                maxSalary = emp.getEmployee_salary();
            }
        }
        return maxSalary;
    }

    public List<String> getTop10HighestEarningEmployeeNames() {
        return client.getAllEmployees().stream()
                .filter(e -> e != null && e.getEmployee_salary() != null)
                .sorted(Comparator.comparing(Employee::getEmployee_salary).reversed())
                .limit(10)
                .map(Employee::getEmployee_name)
                .collect(Collectors.toList());
    }


    public Employee createEmployee(EmployeeCreateRequest request) {
        return client.createEmployee(request);
    }

    public String deleteEmployeeById(String name) {
        boolean deleted = client.deleteEmployeeByName(name);
        if (deleted) {
            return name;
        }
        return null;
    }
}
