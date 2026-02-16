package com.reliaquest.api.client;

import com.reliaquest.api.config.ApiServiceConfigurations;
import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MockEmployeeServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ApiServiceConfigurations apiServiceConfigurations;

    @InjectMocks
    private MockEmployeeServiceClient mockEmployeeServiceClient;

    private List<Employee> mockEmployees;
    private Employee mockEmployee;
    private UUID mockId;
    private BaseEmployee mockBaseEmployee;
    private String mockApiUrl;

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
        
        mockApiUrl = "http://mock-api.example.com";
        when(apiServiceConfigurations.getApiUrl()).thenReturn(mockApiUrl);
        
        // Initialize the client
        mockEmployeeServiceClient.init();
    }

    @Test
    void getAllEmployees_Success() {
        // Arrange
        Response<List<Employee>> mockResponse = Response.handledWith(mockEmployees);
        
        ResponseEntity<Response<List<Employee>>> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<Employee> result = mockEmployeeServiceClient.getAllEmployees();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(restTemplate, times(1)).exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class));
    }

    @Test
    void getAllEmployees_EmptyResponse() {
        // Arrange
        Response<List<Employee>> mockResponse = Response.handledWith(Collections.emptyList());
        
        ResponseEntity<Response<List<Employee>>> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = mockEmployeeServiceClient.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(restTemplate, times(1)).exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class));
    }


    @Test
    void getEmployeeById_Success() {

        Response<Employee> mockResponse = Response.handledWith(mockEmployee);
        
        ResponseEntity<Response<Employee>> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.exchange(
                eq(mockApiUrl + "/employee/" + mockId.toString()),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        Employee result = mockEmployeeServiceClient.getEmployeeById(mockId.toString());

        assertNotNull(result);
        assertEquals(mockId, result.getId());
        assertEquals("John Doe", result.getName());
        verify(restTemplate, times(1)).exchange(
                eq(mockApiUrl + "/employee/" + mockId.toString()),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class));
    }


    @Test
    void createEmployee_Success() {
        // Arrange
        Response<Employee> mockResponse = Response.handledWith(mockEmployee);

        ResponseEntity<Response<Employee>> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        Employee result = mockEmployeeServiceClient.createEmployee(mockBaseEmployee);

        // Assert
        assertNotNull(result);
        assertEquals(mockId, result.getId());
        assertEquals("John Doe", result.getName());
        verify(restTemplate, times(1)).exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class));
    }

    @Test
    void deleteEmployeeById_Success() {
        // Arrange
        Response<Boolean> mockResponse = Response.handledWith(true);
        
        ResponseEntity<Response<Boolean>> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        Boolean result = mockEmployeeServiceClient.deleteEmployeeById("John Doe");

        // Assert
        assertTrue(result);
        verify(restTemplate, times(1)).exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class));
    }

    @Test
    void deleteEmployeeById_Failure() {
        // Arrange
        Response<Boolean> mockResponse = Response.handledWith(false);
        
        ResponseEntity<Response<Boolean>> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        Boolean result = mockEmployeeServiceClient.deleteEmployeeById("NonExistent");

        // Assert
        assertFalse(result);
        verify(restTemplate, times(1)).exchange(
                eq(mockApiUrl + "/employee"),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class));
    }

    @Test
    void exchange_HttpClientErrorException_ThrowsHttpClientErrorException() {
        // Arrange
        HttpClientErrorException exception = HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST, "Bad Request", null, null, null);
        
        when(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(),
                any(ParameterizedTypeReference.class)))
                .thenThrow(exception);

        // Act & Assert
        assertThrows(HttpClientErrorException.class, () -> {
            mockEmployeeServiceClient.getEmployeeById(mockId.toString());
        });
    }

    @Test
    void exchange_GenericException_ThrowsException() {
        // Arrange
        RuntimeException exception = new RuntimeException("Test exception");
        
        when(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(),
                any(ParameterizedTypeReference.class)))
                .thenThrow(exception);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            mockEmployeeServiceClient.getEmployeeById(mockId.toString());
        });
    }
}
