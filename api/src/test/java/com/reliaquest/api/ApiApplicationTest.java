package com.reliaquest.api;

import com.reliaquest.api.client.MockEmployeeServiceClient;
import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiApplicationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;
    
    @MockBean
    private MockEmployeeServiceClient mockEmployeeServiceClient;
    
    private List<Employee> mockEmployees;
    private Employee mockEmployee;
    private UUID mockId;

    private String getRootUrl() {
        return "http://localhost:" + port + "/api/v1/employee";
    }
    
    @BeforeEach
    void setUp() {
        mockId = UUID.randomUUID();
        mockEmployee = new Employee(mockId, "John Doe", 75000, 30, "Developer", "john.doe@example.com");
        
        mockEmployees = Arrays.asList(
            new Employee(UUID.randomUUID(), "John Doe", 75000, 30, "Developer", "john.doe@example.com"),
            new Employee(UUID.randomUUID(), "Jane Smith", 85000, 35, "Senior Developer", "jane.smith@example.com"),
            new Employee(UUID.randomUUID(), "Bob Johnson", 95000, 40, "Team Lead", "bob.johnson@example.com")
        );
        
        // Setup mock responses
        when(mockEmployeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);
        when(mockEmployeeServiceClient.getEmployeeById(anyString())).thenReturn(mockEmployee);
        when(mockEmployeeServiceClient.createEmployee(any(BaseEmployee.class))).thenReturn(mockEmployee);
        when(mockEmployeeServiceClient.deleteEmployeeById(anyString())).thenReturn(true);
    }

    @Test
    void testGetAllEmployees() {
        ResponseEntity<List<Employee>> response = restTemplate.exchange(
                getRootUrl(),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
    }

    @Test
    void testCreateAndGetEmployee() {
        // Create a new employee
        BaseEmployee newEmployee = new BaseEmployee(null, "Test User", 50000, 25, "Test Engineer");
        
        ResponseEntity<Employee> createResponse = restTemplate.postForEntity(
                getRootUrl(), newEmployee, Employee.class);
        
        assertEquals(HttpStatus.OK, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        assertNotNull(createResponse.getBody().getId());
        assertEquals("John Doe", createResponse.getBody().getName());
        
        // Get the created employee by ID
        String employeeId = createResponse.getBody().getId().toString();
        ResponseEntity<Employee> getResponse = restTemplate.getForEntity(
                getRootUrl() + "/" + employeeId, Employee.class);
        
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertNotNull(getResponse.getBody());
        assertEquals(mockId, getResponse.getBody().getId());
    }

    @Test
    void testGetHighestSalary() {
        ResponseEntity<Integer> response = restTemplate.getForEntity(
                getRootUrl() + "/highestSalary", Integer.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() > 0);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        // Setup specific mock for this test
        List<String> topEmployees = Arrays.asList("Bob Johnson", "Jane Smith", "John Doe");
        when(mockEmployeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);
        
        ResponseEntity<List<String>> response = restTemplate.exchange(
                getRootUrl() + "/topTenHighestEarningEmployeeNames",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
    }

    @Test
    void testEmployeeSearchByName() {
        // Setup specific mock for this test
        Employee uniqueEmployee = new Employee(UUID.randomUUID(), "UniqueSearchName", 60000, 30, "Search Test", "unique@example.com");
        when(mockEmployeeServiceClient.getAllEmployees()).thenReturn(List.of(uniqueEmployee));
        
        ResponseEntity<List<Employee>> response = restTemplate.exchange(
                getRootUrl() + "/search/UniqueSearchName",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
        assertTrue(response.getBody().stream()
                .anyMatch(e -> e.getName().contains("UniqueSearchName")));
    }

    @Test
    void testCreateAndDeleteEmployee() {
        // Create a new employee
        BaseEmployee newEmployee = new BaseEmployee(null, "DeleteTest", 55000, 28, "To Be Deleted");
        
        ResponseEntity<Employee> createResponse = restTemplate.postForEntity(
                getRootUrl(), newEmployee, Employee.class);
        
        assertEquals(HttpStatus.OK, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        
        // Delete the employee
        String employeeId = createResponse.getBody().getId().toString();
        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                getRootUrl() + "/" + employeeId,
                HttpMethod.DELETE,
                null,
                String.class
        );
        
        assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());
        assertEquals("true", deleteResponse.getBody());
    }
}
