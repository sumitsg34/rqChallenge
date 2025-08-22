package com.reliaquest.api.controller;

import com.reliaquest.api.exception.DataValidationException;
import com.reliaquest.api.exception.ServiceException;
import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private List<Employee> mockEmployees;
    private Employee mockEmployee;
    private UUID mockId;
    private BaseEmployee mockBaseEmployee;

    @BeforeEach
    void setUp() {
        mockId = UUID.randomUUID();
        mockEmployee = new Employee(mockId, "John Doe", 75000, 30, "Developer", "john.doe@example.com");
        mockBaseEmployee = new BaseEmployee(null, "New Employee", 80000, 25, "Junior Developer");
        
        mockEmployees = Arrays.asList(
            new Employee(UUID.randomUUID(), "John Doe", 75000, 30, "Developer", "john.doe@example.com"),
            new Employee(UUID.randomUUID(), "Jane Smith", 85000, 35, "Senior Developer", "jane.smith@example.com"),
            new Employee(UUID.randomUUID(), "Bob Johnson", 95000, 40, "Team Lead", "bob.johnson@example.com")
        );
    }

    @Test
    void getAllEmployees_Success() {
        // Arrange
        when(employeeService.getAllEmployees()).thenReturn(mockEmployees);

        // Act
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, response.getBody().size());
        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_Success() {

        String searchString = "John";
        List<Employee> filteredEmployees = List.of(mockEmployee);
        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(filteredEmployees);

        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("John Doe", response.getBody().get(0).getName());
        verify(employeeService, times(1)).getEmployeesByNameSearch(searchString);
    }

    @Test
    void getEmployeeById_Success() {

        when(employeeService.getEmployeeById(mockId.toString())).thenReturn(mockEmployee);

        ResponseEntity<Employee> response = employeeController.getEmployeeById(mockId.toString());

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockId, response.getBody().getId());
        assertEquals("John Doe", response.getBody().getName());
        verify(employeeService, times(1)).getEmployeeById(mockId.toString());
    }

    @Test
    void getHighestSalaryOfEmployees_Success() {

        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(95000);

        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(95000, response.getBody());
        verify(employeeService, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_Success() {

        List<String> topEmployees = Arrays.asList("Bob Johnson", "Jane Smith", "John Doe");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topEmployees);

        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, response.getBody().size());
        assertEquals("Bob Johnson", response.getBody().get(0));
        verify(employeeService, times(1)).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void createEmployee_Success() {

        when(employeeService.createEmployee(any(BaseEmployee.class))).thenReturn(mockEmployee);

        ResponseEntity<Employee> response = employeeController.createEmployee(mockBaseEmployee);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("John Doe", response.getBody().getName());
        verify(employeeService, times(1)).createEmployee(mockBaseEmployee);
    }

    @Test
    void deleteEmployeeById_Success() {

        String employeeId = mockId.toString();
        when(employeeService.deleteEmployeeByName(employeeId)).thenReturn(true);

        ResponseEntity<String> response = employeeController.deleteEmployeeById(employeeId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("true", response.getBody());
        verify(employeeService, times(1)).deleteEmployeeByName(employeeId);
    }

    @Test
    void getAllEmployees_EmptyList() {
        // Arrange
        when(employeeService.getAllEmployees()).thenReturn(List.of());

        // Act
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_NoMatches() {
        // Arrange
        String searchString = "NonExistent";
        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(List.of());

        // Act
        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(employeeService, times(1)).getEmployeesByNameSearch(searchString);
    }

    @Test
    void getEmployeeById_ThrowsException() {
        // Arrange
        String invalidId = "invalid-id";
        when(employeeService.getEmployeeById(invalidId)).thenThrow(new DataValidationException("Invalid employee id"));

        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeController.getEmployeeById(invalidId));
        verify(employeeService, times(1)).getEmployeeById(invalidId);
    }

    @Test
    void createEmployee_ValidationError() {
        // Arrange
        BaseEmployee invalidEmployee = new BaseEmployee(null, "", 0, 0, "");
        when(employeeService.createEmployee(invalidEmployee)).thenThrow(
            new DataValidationException("Employee validation failed"));

        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeController.createEmployee(invalidEmployee));
        verify(employeeService, times(1)).createEmployee(invalidEmployee);
    }

    @Test
    void deleteEmployeeById_Failure() {
        // Arrange
        String employeeId = "non-existent";
        when(employeeService.deleteEmployeeByName(employeeId)).thenReturn(false);

        // Act
        ResponseEntity<String> response = employeeController.deleteEmployeeById(employeeId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("false", response.getBody());
        verify(employeeService, times(1)).deleteEmployeeByName(employeeId);
    }

    @Test
    void getHighestSalaryOfEmployees_ServiceException() {
        // Arrange
        when(employeeService.getHighestSalaryOfEmployees()).thenThrow(new ServiceException("No employees found"));

        // Act & Assert
        assertThrows(ServiceException.class, () -> employeeController.getHighestSalaryOfEmployees());
        verify(employeeService, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_EmptyList() {
        // Arrange
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(List.of());

        // Act
        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(employeeService, times(1)).getTopTenHighestEarningEmployeeNames();
    }
}
