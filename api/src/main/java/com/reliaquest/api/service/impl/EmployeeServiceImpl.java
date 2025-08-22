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

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private MockEmployeeServiceClient employeeServiceClient;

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

    @Cacheable("topTen")
    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employees");
        List<Employee> employees = getAllEmployees();
        employees.sort((e1, e2) -> e2.getSalary().compareTo(e1.getSalary()));
        return employees.stream().limit(10).map(Employee::getName).toList();
    }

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

        // evict the cache


        return newEmployee;
    }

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
