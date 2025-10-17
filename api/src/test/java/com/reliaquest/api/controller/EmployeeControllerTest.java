package com.reliaquest.api.controller;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeCreateRequest;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService service;

    @InjectMocks
    private EmployeeController controller;

    private List<Employee> multipleEmployees;
    private Employee singleEmployee;

    @BeforeEach
    void multipleEmployees() {
        multipleEmployees = List.of(
                new Employee("6143b0d6-383e-44ef-a628-3d0fbdcb6708", "Sima Koss", 337654, 37, "Hospitality Consultant", "opela@company.com"),
                new Employee("70af1144-9005-46e4-abdc-0427c8fed388", "Delena Greenfelder", 431684, 62, "Principal Banking Officer", "cosmococo@company.com"),
                new Employee("3f57ee12-5d8e-4bca-96be-a5f1287c8038", "Nakia Mann DVM", 229395, 17, "Retail Officer", "tempsoft@company.com")
        );

        
    }

    @BeforeEach
    void singleEmployee() {
        singleEmployee = multipleEmployees.get(0);
    }

    @Test
    void testGetAllEmployees_Success() {
        when(service.getAllEmployees()).thenReturn(multipleEmployees);
        ResponseEntity<List<Employee>> response = controller.getAllEmployees();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
        verify(service, times(1)).getAllEmployees();
    }

    @Test
    void testGetAllEmployees_EmptyList() {
        when(service.getAllEmployees()).thenReturn(new ArrayList<>());
        ResponseEntity<List<Employee>> response = controller.getAllEmployees();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void testGetEmployeesByNameSearch_Success() {
        List<Employee> searchResults = List.of(singleEmployee);
        when(service.getEmployeesByNameSearch("Sima")).thenReturn(searchResults);
        ResponseEntity<List<Employee>> response = controller.getEmployeesByNameSearch("Sima");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Sima Koss", response.getBody().get(0).getEmployee_name());
        verify(service, times(1)).getEmployeesByNameSearch("Sima");
    }

    @Test
    void testGetEmployeesByNameSearch_NoResults() {
        when(service.getEmployeesByNameSearch("NonExistent")).thenReturn(new ArrayList<>());
        ResponseEntity<List<Employee>> response = controller.getEmployeesByNameSearch("NonExistent");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void testGetEmployeeById_Success() {
        when(service.getEmployeeById("6143b0d6-383e-44ef-a628-3d0fbdcb6708")).thenReturn(singleEmployee);
        ResponseEntity<Employee> response = controller.getEmployeeById("6143b0d6-383e-44ef-a628-3d0fbdcb6708");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("6143b0d6-383e-44ef-a628-3d0fbdcb6708", response.getBody().getId());
        assertEquals("Sima Koss", response.getBody().getEmployee_name());
        verify(service, times(1)).getEmployeeById("6143b0d6-383e-44ef-a628-3d0fbdcb6708");
    }

    @Test
    void testGetEmployeeById_NotFound() {
        when(service.getEmployeeById("999")).thenThrow(new EmployeeNotFoundException("Employee not found: 999"));
        assertThrows(EmployeeNotFoundException.class, () -> controller.getEmployeeById("999"));
        verify(service, times(1)).getEmployeeById("999");
    }

    @Test
    void testGetHighestSalaryOfEmployees_Success() {
        when(service.getHighestSalaryOfEmployees()).thenReturn(431684);
        ResponseEntity<Integer> response = controller.getHighestSalaryOfEmployees();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(431684, response.getBody());
        verify(service, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void testGetTop10HighestEarningEmployeeNames_Success() {
        List<String> employeeNames = multipleEmployees.stream().map(Employee::getEmployee_name).collect(Collectors.toList());
        when(service.getTop10HighestEarningEmployeeNames()).thenReturn(employeeNames);
        ResponseEntity<List<String>> response = controller.getTopTenHighestEarningEmployeeNames();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
        verify(service, times(1)).getTop10HighestEarningEmployeeNames();
    }

    @Test
    void testCreateEmployee_Success() {
        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setName("Ash");
        request.setSalary(346);
        request.setAge(34);
        request.setTitle("Financial Advisor");
        when(service.createEmployee(any(EmployeeCreateRequest.class))).thenReturn(new Employee( "new-id", "Ash", 346, 34, "software", "ash@company.com"));
        ResponseEntity<Employee> response = controller.createEmployee(request);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Ash", response.getBody().getEmployee_name());
        verify(service, times(1)).createEmployee(any(EmployeeCreateRequest.class));
    }

    @Test
    void testDeleteEmployeeById_Success() {
        when(service.deleteEmployeeById("Sima Koss")).thenReturn("Sima Koss");
        ResponseEntity<String> response = controller.deleteEmployeeById("Sima Koss");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Sima Koss", response.getBody());
        verify(service, times(1)).deleteEmployeeById("Sima Koss");
    }
}