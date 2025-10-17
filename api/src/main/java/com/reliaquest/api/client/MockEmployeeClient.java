package com.reliaquest.api.client;

import com.reliaquest.api.exception.CustomException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeCreateRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.EmployeeResponse;
import com.reliaquest.api.model.SingleEmployeeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component
@RequiredArgsConstructor
public class MockEmployeeClient {

    private static final Logger log = LoggerFactory.getLogger(MockEmployeeClient.class);

    @Value("${reliaquest.mock-api-base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<Employee> getAllEmployees() {
        log.debug("Fetching all employees from {}", baseUrl);
        try {
            ResponseEntity<EmployeeResponse> response = restTemplate.getForEntity(baseUrl, EmployeeResponse.class);
            return response.getBody().getData();
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Employees not found");
            throw new EmployeeNotFoundException("Employees not found");
        } catch (HttpClientErrorException ex) {
            log.error("HTTP error when fetching employees: {} - {}", ex.getStatusCode(), ex.getMessage());
            throw new CustomException("Failed to fetching employees: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Unexpected error when fetching employees", ex);
            throw new CustomException("Unexpected error fetching employees: " + ex.getMessage());
        }
    }

    public Employee getEmployeeById(String id) {
        try {
            ResponseEntity<SingleEmployeeResponse> response = restTemplate.getForEntity(baseUrl + "/" + id, SingleEmployeeResponse.class);
            return response.getBody().getData();
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Employee not found: {}", id);
            throw new EmployeeNotFoundException("Employee not found: " + id);
        } catch (HttpClientErrorException ex) {
            log.error("HTTP error when getting employee: {} - {}", ex.getStatusCode(), ex.getMessage());
            throw new CustomException("Failed to get employee: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Unexpected error when get employee", ex);
            throw new CustomException("Unexpected error deleting employee: " + ex.getMessage());
        }
    }

    public Employee createEmployee(EmployeeCreateRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<EmployeeCreateRequest> entity = new HttpEntity<>(request, headers);
            ResponseEntity<SingleEmployeeResponse> response = restTemplate.postForEntity(baseUrl, entity, SingleEmployeeResponse.class);
            return response.getBody().getData();
        } catch (HttpClientErrorException ex) {
            log.error("HTTP error when creating employee: {} - {}", ex.getStatusCode(), ex.getMessage());
            throw new CustomException("Failed to create employee: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Unexpected error when creating employee", ex);
            throw new CustomException("Unexpected error creating employee: " + ex.getMessage());
        }
    }

    public boolean deleteEmployeeByName(String name) {
        try {
            restTemplate.delete(baseUrl + "/" + name);
            return true;
        } catch (Exception ex) {
            log.warn("Delete failed - not found: {}", name);
            throw new EmployeeNotFoundException("Employee not found: " + name);
        }
    }
}