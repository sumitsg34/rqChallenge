package com.reliaquest.api.service.impl;

import com.reliaquest.api.client.MockEmployeeServiceClient;
import com.reliaquest.api.exception.DataValidationException;
import com.reliaquest.api.exception.ServiceException;
import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.HttpClientErrorException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private MockEmployeeServiceClient employeeServiceClient;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private List<Employee> mockEmployees;
    private Employee mockEmployee;
    private UUID mockId;

    @BeforeEach
    void setUp() {
        mockId = UUID.randomUUID();
        mockEmployee = new Employee(mockId, "John Doe", 75000, 30, "Developer", "john.doe@example.com");
        
        mockEmployees = Arrays.asList(
            new Employee(UUID.randomUUID(), "John Doe", 75000, 30, "Developer", "john.doe@example.com"),
            new Employee(UUID.randomUUID(), "Jane Smith", 85000, 35, "Senior Developer", "jane.smith@example.com"),
            new Employee(UUID.randomUUID(), "Bob Johnson", 95000, 40, "Team Lead", "bob.johnson@example.com")
        );
    }

    @Test
    void getAllEmployees_Success() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getAllEmployees_EmptyList_ThrowsServiceException() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ServiceException.class, () -> employeeService.getAllEmployees());
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_Success() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);
        String searchString = "Jane";

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch(searchString);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_WithSpecialChars_Success() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);
        String searchString = "Jane!@#";

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch(searchString);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_NoMatches() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);
        String searchString = "NonExistentName";

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch(searchString);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_NullName() {
        // Arrange
        List<Employee> employeesWithNullName = new ArrayList<>(mockEmployees);
        employeesWithNullName.add(new Employee(UUID.randomUUID(), null, 70000, 28, "Analyst", "analyst@example.com"));
        when(employeeServiceClient.getAllEmployees()).thenReturn(employeesWithNullName);
        String searchString = "Analyst"; // This won't match the null name

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch(searchString);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeeById_Success() {
        // Arrange
        when(employeeServiceClient.getEmployeeById(mockId.toString())).thenReturn(mockEmployee);

        // Act
        Employee result = employeeService.getEmployeeById(mockId.toString());

        // Assert
        assertNotNull(result);
        assertEquals(mockId, result.getId());
        assertEquals("John Doe", result.getName());
        verify(employeeServiceClient, times(1)).getEmployeeById(mockId.toString());
    }

    @Test
    void getEmployeeById_EmptyId_ThrowsDataValidationException() {
        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeService.getEmployeeById(""));
        verify(employeeServiceClient, never()).getEmployeeById(any());
    }

    @Test
    void getEmployeeById_ClientError_ThrowsDataValidationException() {
        // Arrange
        when(employeeServiceClient.getEmployeeById(mockId.toString()))
                .thenThrow(mock(HttpClientErrorException.class));

        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeService.getEmployeeById(mockId.toString()));
        verify(employeeServiceClient, times(1)).getEmployeeById(mockId.toString());
    }

    @Test
    void getHighestSalaryOfEmployees_Success() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);

        // Act
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Assert
        assertEquals(95000, result);
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_Success() {
        // Arrange
        when(employeeServiceClient.getAllEmployees()).thenReturn(mockEmployees);

        // Act
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Bob Johnson", result.get(0)); // Highest salary
        assertEquals("Jane Smith", result.get(1));  // Second highest
        assertEquals("John Doe", result.get(2));    // Third highest
        verify(employeeServiceClient, times(1)).getAllEmployees();
    }

    @Test
    void createEmployee_Success() {
        // Arrange
        BaseEmployee baseEmployee = new BaseEmployee(null, "New Employee", 80000, 25, "Junior Developer");
        when(employeeServiceClient.createEmployee(any(BaseEmployee.class))).thenReturn(
                new Employee(UUID.randomUUID(), "New Employee", 80000, 25, "Junior Developer", "new.employee@example.com")
        );

        // Act
        Employee result = employeeService.createEmployee(baseEmployee);

        // Assert
        assertNotNull(result);
        assertEquals("New Employee", result.getName());
        assertEquals(80000, result.getSalary());
        verify(employeeServiceClient, times(1)).createEmployee(any(BaseEmployee.class));
    }

    @Test
    void createEmployee_NullEmployee_ThrowsDataValidationException() {
        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeService.createEmployee(null));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void createEmployee_InvalidEmployee_ThrowsDataValidationException() {
        // Arrange - employee with no name
        BaseEmployee baseEmployee = new BaseEmployee(null, "", 80000, 25, "Junior Developer");

        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeService.createEmployee(baseEmployee));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void createEmployee_NullSalary_ThrowsDataValidationException() {
        // Arrange
        BaseEmployee baseEmployee = new BaseEmployee(null, "New Employee", null, 25, "Junior Developer");

        // Act & Assert
        DataValidationException exception = assertThrows(DataValidationException.class, 
            () -> employeeService.createEmployee(baseEmployee));
        assertTrue(exception.getMessage().contains("salary cannot be empty"));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void createEmployee_NegativeSalary_ThrowsDataValidationException() {
        // Arrange
        BaseEmployee baseEmployee = new BaseEmployee(null, "New Employee", -5000, 25, "Junior Developer");

        // Act & Assert
        DataValidationException exception = assertThrows(DataValidationException.class, 
            () -> employeeService.createEmployee(baseEmployee));
        assertTrue(exception.getMessage().contains("salary cannot be empty or less than 0"));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void createEmployee_InvalidAge_ThrowsDataValidationException() {
        // Arrange
        BaseEmployee baseEmployee = new BaseEmployee(null, "New Employee", 80000, 15, "Junior Developer");

        // Act & Assert
        DataValidationException exception = assertThrows(DataValidationException.class, 
            () -> employeeService.createEmployee(baseEmployee));
        assertTrue(exception.getMessage().contains("age cannot be empty or less than 16"));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void createEmployee_NullAge_ThrowsDataValidationException() {
        // Arrange
        BaseEmployee baseEmployee = new BaseEmployee(null, "New Employee", 80000, null, "Junior Developer");

        // Act & Assert
        DataValidationException exception = assertThrows(DataValidationException.class, 
            () -> employeeService.createEmployee(baseEmployee));
        assertTrue(exception.getMessage().contains("age cannot be empty"));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void createEmployee_EmptyTitle_ThrowsDataValidationException() {
        // Arrange
        BaseEmployee baseEmployee = new BaseEmployee(null, "New Employee", 80000, 25, "");

        // Act & Assert
        DataValidationException exception = assertThrows(DataValidationException.class, 
            () -> employeeService.createEmployee(baseEmployee));
        assertTrue(exception.getMessage().contains("title cannot be empty"));
        verify(employeeServiceClient, never()).createEmployee(any());
    }

    @Test
    void deleteEmployeeByName_Success() {
        // Arrange
        String employeeName = "John Doe";
        when(employeeServiceClient.deleteEmployeeById(employeeName)).thenReturn(true);

        // Act
        Boolean result = employeeService.deleteEmployeeByName(employeeName);

        // Assert
        assertTrue(result);
        verify(employeeServiceClient, times(1)).deleteEmployeeById(employeeName);
    }

    @Test
    void deleteEmployeeByName_EmptyName_ThrowsDataValidationException() {
        // Act & Assert
        assertThrows(DataValidationException.class, () -> employeeService.deleteEmployeeByName(""));
        verify(employeeServiceClient, never()).deleteEmployeeById(any());
    }

    @Test
    void deleteEmployeeByName_WithSpecialChars_Success() {
        // Arrange
        String employeeName = "John!@#";
        String sanitizedName = "John";
        when(employeeServiceClient.deleteEmployeeById(sanitizedName)).thenReturn(true);

        // Act
        Boolean result = employeeService.deleteEmployeeByName(employeeName);

        // Assert
        assertTrue(result);
        verify(employeeServiceClient, times(1)).deleteEmployeeById(sanitizedName);
    }

    @Test
    void deleteEmployeeByName_Failure() {
        // Arrange
        String employeeName = "Nonexistent Employee";
        when(employeeServiceClient.deleteEmployeeById(employeeName)).thenReturn(false);

        // Act
        Boolean result = employeeService.deleteEmployeeByName(employeeName);

        // Assert
        assertFalse(result);
        verify(employeeServiceClient, times(1)).deleteEmployeeById(employeeName);
    }
}
