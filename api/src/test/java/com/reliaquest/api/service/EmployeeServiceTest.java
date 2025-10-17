package com.reliaquest.api.service;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeCreateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private MockEmployeeClient mockClient;

    @InjectMocks
    private EmployeeService service;

    private List<Employee> mockEmployees;

    @BeforeEach
    void setUp() {
        mockEmployees = List.of(
                new Employee("6143b0d6-383e-44ef-a628-3d0fbdcb6708", "Sima Koss", 337654, 37, "Hospitality Consultant", "opela@company.com"),
                new Employee("70af1144-9005-46e4-abdc-0427c8fed388", "Delena Greenfelder", 431684, 62, "Principal Banking Officer", "cosmococo@company.com"),
                new Employee("3f57ee12-5d8e-4bca-96be-a5f1287c8038", "Nakia Mann DVM", 229395, 17, "Retail Officer", "tempsoft@company.com"),
                new Employee("48dbb6b8-f86f-430e-b060-3ea60c3484a4", "Mei MacGyver", 370850, 50, "Regional Sales Associate", "2legit2quit@company.com"),
                new Employee("870a2caf-4a8d-4515-9543-4d50cb2c1aa7", "Mauro Cummings", 431552, 61, "Corporate Specialist", "keepitdope_joe@company.com"),
                new Employee("ba71e5de-6569-4689-a396-8aca8b88daba", "Audie Jones", 148779, 60, "Regional Advertising Technician", "namfix@company.com"),
                new Employee("1fa8590f-d4c1-4990-a9a7-ee168995a740", "Dr. Gwenda Gutmann", 206522, 32, "Global Retail Representative", "span@company.com"),
                new Employee("924b9ec0-dd66-4d30-8e7d-c92db88a1ed5", "Lanny Prosacco", 43925, 44, "Future Developer", "lotlux@company.com"),
                new Employee("11c5a36a-a6ab-47f3-846e-b8e17af1a271", "Mitchell Weber", 408946, 62, "National Accounting Executive", "blade_runnerz@company.com"),
                new Employee("5a614ba4-6447-4659-b63c-16302a3aa245", "Kennith Grady", 225451, 34, "District Real-Estate Planner", "overhold@company.com"),
                new Employee("c7d9d8fe-03eb-4fd9-84fb-030c8f0ba3e5", "Alfonzo Swaniawski", 156307, 16, "National Education Analyst", "lotstring@company.com"),
                new Employee("e25b0e89-9660-41f9-8709-512cd8dbd6bd", "Dianne Kautzer MD", 479381, 60, "Government Facilitator", "lotstring@company.com"),
                new Employee("f2b2cf51-db21-4d68-a1cb-6cd734a55ae5", "Rene Schmeler", 260296, 24, "Global Facilitator", "colonelkickass@company.com")
        );
    }

    @Test
    void testGetAllEmployees_Success() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        List<Employee> result = service.getAllEmployees();
        assertNotNull(result);
        assertEquals(13, result.size());
        verify(mockClient, times(1)).getAllEmployees();
    }

    @Test
    void testGetAllEmployees_EmptyList() {
        when(mockClient.getAllEmployees()).thenReturn(new ArrayList<>());
        List<Employee> result = service.getAllEmployees();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockClient, times(1)).getAllEmployees();
    }

    @Test
    void testGetEmployeesByNameSearch_ExactMatch() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        List<Employee> result = service.getEmployeesByNameSearch("Sima Koss");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Sima Koss", result.get(0).getEmployee_name());
    }

    @Test
    void testGetEmployeesByNameSearch_PartialMatch() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        List<Employee> result = service.getEmployeesByNameSearch("Mitchell");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().allMatch(e -> e.getEmployee_name().toLowerCase().contains("mitchell")));
    }

    @Test
    void testGetEmployeesByNameSearch_MultipleMatches() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        List<Employee> result = service.getEmployeesByNameSearch("er");
        assertNotNull(result);
        assertTrue(result.size() >= 5);
        assertTrue(result.stream().allMatch(e -> e.getEmployee_name().toLowerCase().contains("er")));
    }

    @Test
    void testGetEmployeesByNameSearch_NoMatch() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        List<Employee> result = service.getEmployeesByNameSearch("RAndom");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    @Test
    void testGetEmployeeById_Success() {
        Employee expected = mockEmployees.get(0);
        when(mockClient.getEmployeeById("6143b0d6-383e-44ef-a628-3d0fbdcb6708")).thenReturn(expected);
        Employee result = service.getEmployeeById("6143b0d6-383e-44ef-a628-3d0fbdcb6708");
        assertNotNull(result);
        assertEquals("6143b0d6-383e-44ef-a628-3d0fbdcb6708", result.getId());
        assertEquals("Sima Koss", result.getEmployee_name());
        verify(mockClient, times(1)).getEmployeeById("6143b0d6-383e-44ef-a628-3d0fbdcb6708");
    }

    @Test
    void testGetEmployeeById_NotFound() {
        when(mockClient.getEmployeeById("999")).thenThrow(new EmployeeNotFoundException("Employee not found: 999"));
        assertThrows(EmployeeNotFoundException.class, () -> service.getEmployeeById("999"));
        verify(mockClient, times(1)).getEmployeeById("999");
    }

    @Test
    void testGetHighestSalary_Success() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        Integer result = service.getHighestSalaryOfEmployees();
        assertNotNull(result);
        assertEquals(479381, result); // Dianne Kautzer MD has highest salary
        verify(mockClient, times(1)).getAllEmployees();
    }

    @Test
    void testGetHighestSalary_SingleEmployee() {
        List<Employee> singleEmployee = List.of(
                new Employee("1", "John Doe", 50000, 30, "Developer", "jdoe@company.com")
        );
        when(mockClient.getAllEmployees()).thenReturn(singleEmployee);
        Integer result = service.getHighestSalaryOfEmployees();
        assertNotNull(result);
        assertEquals(50000, result);
    }

    @Test
    void testGetTop10HighestEarning_Success() {
        when(mockClient.getAllEmployees()).thenReturn(mockEmployees);
        List<String> result = service.getTop10HighestEarningEmployeeNames();
        assertNotNull(result);
        assertEquals(10, result.size());
        assertEquals("Dianne Kautzer MD", result.get(0));
    }

    @Test
    void testGetTop10HighestEarning_WithNullSalaries() {
        List<Employee> employeesWithNulls = new ArrayList<>(mockEmployees);
        employeesWithNulls.add(new Employee("12", "Jijuja", null, 30, "Tester", "Jijuja@company.com"));
        when(mockClient.getAllEmployees()).thenReturn(employeesWithNulls);
        List<String> result = service.getTop10HighestEarningEmployeeNames();
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    void testCreateEmployee_Success() {
        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setName("Ashwini");
        request.setSalary(3456);
        request.setAge(31);
        request.setTitle("Software");

        Employee expected = new Employee(
                "d005f39a-beb8-4390-afec-fd54e91d94ee",
                "Ashwini",
                3456,
                31,
                "Software",
                "Software@company.com"
        );

        when(mockClient.createEmployee(request)).thenReturn(expected);
        Employee result = service.createEmployee(request);
        assertNotNull(result);
        assertEquals("Ashwini", result.getEmployee_name());
        assertEquals(3456, result.getEmployee_salary());
        assertEquals(31, result.getEmployee_age());
        assertEquals("Software", result.getEmployee_title());
        verify(mockClient, times(1)).createEmployee(request);
    }

    @Test
    void testCreateEmployee_MinimumAge() {
        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setName("Min EMp");
        request.setSalary(50000);
        request.setAge(16);
        request.setTitle("Intern");
        Employee expected = new Employee("id", "Min EMp", 50000, 16, "Intern", "Min@company.com");
        when(mockClient.createEmployee(request)).thenReturn(expected);
        Employee result = service.createEmployee(request);
        assertNotNull(result);
        assertEquals(16, result.getEmployee_age());
    }

    @Test
    void testDeleteEmployee_Success() {
        when(mockClient.deleteEmployeeByName("Sima Koss")).thenReturn(true);
        String result = service.deleteEmployeeById("Sima Koss");
        assertNotNull(result);
        assertEquals("Sima Koss", result);
        verify(mockClient, times(1)).deleteEmployeeByName("Sima Koss");
    }

    @Test
    void testDeleteEmployee_NotFound() {
        when(mockClient.deleteEmployeeByName("NonExistent"))
                .thenThrow(new EmployeeNotFoundException("Employee not found: NonExistent"));
        assertThrows(EmployeeNotFoundException.class, () -> service.deleteEmployeeById("NonExistent"));
        verify(mockClient, times(1)).deleteEmployeeByName("NonExistent");
    }
}