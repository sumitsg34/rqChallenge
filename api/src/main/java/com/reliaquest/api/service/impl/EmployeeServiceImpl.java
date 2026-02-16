package com.reliaquest.api.service.impl;

import com.reliaquest.api.client.MockEmployeeServiceClient;
import com.reliaquest.api.exception.DataValidationException;
import com.reliaquest.api.exception.ServiceException;
import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of the EmployeeService interface that provides operations for managing employees.
 * This service interacts with the MockEmployeeServiceClient to perform CRUD operations on employee data.
 * It also implements caching for frequently accessed data to improve performance.
 */
@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private MockEmployeeServiceClient employeeServiceClient;

    /**
     * Retrieves all employees from the system.
     * Results are cached to improve performance on subsequent calls.
     *
     * @return A list of all employees in the system
     * @throws ServiceException if no employees are found
     */
    @Cacheable("employees")
    @Override
    public List<Employee> getAllEmployees() {
        List<Employee> employees = employeeServiceClient.getAllEmployees();

        if(CollectionUtils.isEmpty(employees)) {
            log.error("No employees found");
            throw new ServiceException("No employees found");
        }

        return employees;
    }

    /**
     * Searches for employees whose names contain the specified search string.
     * The search is case-sensitive and special characters in the search string are removed.
     *
     * @param searchString The string to search for in employee names
     * @return A list of employees whose names contain the search string
     */
    @Override
    public List<Employee> getEmployeesByNameSearch(String searchString) {
        log.info("Fetching all the employees");
        // removing special characters to sanitize the name
        final String searchKey = searchString.replaceAll("[^a-zA-Z0-9 ]", "");

        List<Employee> employees = getAllEmployees();
        log.debug("Found {} employees", employees.size());
        return employees
                .stream()
                .filter(e -> e.getName() != null && e.getName().contains(searchKey))
                .toList();
    }

    /**
     * Retrieves an employee by their unique identifier.
     *
     * @param id The unique identifier of the employee to retrieve
     * @return The employee with the specified ID
     * @throws DataValidationException if the ID is null, empty, or invalid
     */
    @Override
    public Employee getEmployeeById(String id) {
        log.debug("Fetching employee by id: {}", id);

        if(id == null || id.isEmpty()) {
            throw new DataValidationException("Employee id cannot be empty");
        }

        try {
            return employeeServiceClient.getEmployeeById(id);
        } catch (HttpClientErrorException e) {
            throw new DataValidationException("Invalid employee id: " + id);
        }
    }

    /**
     * Retrieves the highest salary among all employees.
     * Results are cached to improve performance on subsequent calls.
     *
     * @return The highest salary value, or 0 if no employees exist
     */
    @Cacheable("highestSalary")
    @Override
    public Integer getHighestSalaryOfEmployees() {
        log.info("Fetching highest salary of employees");
        List<Employee> employees = getAllEmployees();
        log.debug("iterating over {} employees to get highest salary", employees.size());
        return employees.stream()
                .mapToInt(Employee::getSalary)
                .max()
                .orElse(0);
    }

    /**
     * Retrieves the names of the top ten highest earning employees, sorted by salary in descending order.
     * Results are cached to improve performance on subsequent calls.
     *
     * @return A list containing the names of the top ten highest earning employees
     */
    @Cacheable("topTen")
    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employees");
        List<Employee> employees = getAllEmployees();
        employees.sort((e1, e2) -> e2.getSalary().compareTo(e1.getSalary()));
        return employees.stream().limit(10).map(Employee::getName).toList();
    }

    /**
     * Creates a new employee in the system.
     * This method evicts all cached data to ensure consistency.
     *
     * @param employee The employee data to create
     * @return The newly created employee with a generated ID
     * @throws DataValidationException if the employee data is invalid
     */
    @CacheEvict(cacheNames = {"employees", "highestSalary", "topTen"},
            allEntries = true)
    @Override
    public Employee createEmployee(BaseEmployee employee) {
        log.info("Creating new employee");

        if(employee == null) {
            throw new DataValidationException("Employee cannot be null");
        }

        validateEmployee(employee);

        if(log.isDebugEnabled()) {
            log.debug("Creating employee: {}", employee);
        }

        UUID uuid = UUID.randomUUID();
        employee.setId(uuid); // creating a new UUID for the employee

        Employee newEmployee = employeeServiceClient.createEmployee(employee);
        log.info("Successfully created employee with id: {}", newEmployee.getId());

        return newEmployee;
    }

    /**
     * Deletes an employee by their name.
     * This method evicts all cached data to ensure consistency.
     * Special characters in the name are removed before processing.
     *
     * @param name The name of the employee to delete
     * @return true if the employee was successfully deleted, false otherwise
     * @throws DataValidationException if the name is null or empty
     */
    @CacheEvict(cacheNames = {"employees", "highestSalary", "topTen"},
            allEntries = true)
    @Override
    public Boolean deleteEmployeeByName(String name) {

        log.info("Deleting employee by name: {}", name);

        if(name == null || name.isEmpty()) {
            throw new DataValidationException("Employee name cannot be empty");
        }

        // removing special characters to sanitize the name
        name = name.replaceAll("[^a-zA-Z0-9 ]", "");

        boolean deleted = employeeServiceClient.deleteEmployeeById(name);

        if(deleted) {
            log.info("Successfully deleted employee with name: {}", name);
        } else {
            log.error("Failed to delete employee with name: {}", name);
        }

        return deleted;
    }

    /**
     * Validates the employee data to ensure all required fields are present and valid.
     *
     * @param employee The employee data to validate
     * @throws DataValidationException if any validation errors are found
     */
    private void validateEmployee(BaseEmployee employee) {

        StringBuilder errorMessage = new StringBuilder();

        if(employee.getName() == null || employee.getName().isEmpty()) {
            errorMessage.append("Employee name cannot be empty. ");
        }

        if(employee.getSalary() == null || employee.getSalary() <= 0) {
            errorMessage.append("Employee salary cannot be empty or less than 0. ");
        }

        if(employee.getAge() == null || employee.getAge() < 16) {
            errorMessage.append("Employee age cannot be empty or less than 16. ");
        }

        if(employee.getTitle() == null || employee.getTitle().isEmpty()) {
            errorMessage.append("Employee title cannot be empty. ");
        }

        if(!errorMessage.isEmpty()) {
            throw new DataValidationException(errorMessage.toString());
        }

    }
}
