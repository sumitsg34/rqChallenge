package com.reliaquest.api.controller;

import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller that handles HTTP requests related to employee operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController implements IEmployeeController<Employee, BaseEmployee> {

    @Autowired
    private EmployeeService employeeService;

    /**
     * Retrieves all employees from the system.
     *
     * @return ResponseEntity containing a list of all employees
     * @HTTP 200 OK if successful
     */
    @GetMapping
    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok().body(employeeService.getAllEmployees());
    }

    /**
     * Searches for employees whose names contain the specified search string.
     *
     * @param searchString The string to search for in employee names
     * @return ResponseEntity containing a list of matching employees
     * @HTTP 200 OK if successful
     */
    @GetMapping("/search/{searchString}")
    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(@PathVariable String searchString) {
        return ResponseEntity.ok().body(employeeService.getEmployeesByNameSearch(searchString));
    }

    /**
     * Retrieves an employee by their unique identifier.
     *
     * @param id The unique identifier of the employee to retrieve
     * @return ResponseEntity containing the employee with the specified ID
     * @HTTP 200 OK if successful
     * @HTTP 400 Bad Request if the ID is invalid
     */
    @GetMapping("/{id}")
    @Override
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        return ResponseEntity.ok().body(employeeService.getEmployeeById(id));
    }

    /**
     * Retrieves the highest salary among all employees.
     *
     * @return ResponseEntity containing the highest salary value
     * @HTTP 200 OK if successful
     */
    @GetMapping("/highestSalary")
    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        return ResponseEntity.ok().body(employeeService.getHighestSalaryOfEmployees());
    }

    /**
     * Retrieves the names of the top ten highest earning employees.
     *
     * @return ResponseEntity containing a list of the top ten highest earning employee names
     * @HTTP 200 OK if successful
     */
    @GetMapping("/topTenHighestEarningEmployeeNames")
    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        return ResponseEntity.ok().body(employeeService.getTopTenHighestEarningEmployeeNames());
    }

    /**
     * Creates a new employee in the system.
     *
     * @param employee The employee data to create
     * @return ResponseEntity containing the newly created employee with a generated ID
     * @HTTP 200 OK if successful
     * @HTTP 400 Bad Request if the employee data is invalid
     */
    @PostMapping
    @Override
    public ResponseEntity<Employee> createEmployee(@RequestBody BaseEmployee employee) {
        return ResponseEntity.ok().body(employeeService.createEmployee(employee));
    }

    /**
     * Deletes an employee by their ID.
     *
     * @param id The ID of the employee to delete
     * @return ResponseEntity containing a string representation of the deletion result (true/false)
     * @HTTP 200 OK if successful
     * @HTTP 400 Bad Request if the ID is invalid
     */
    @DeleteMapping("/{id}")
    @Override
    public ResponseEntity<String> deleteEmployeeById(@PathVariable String id) {
        return ResponseEntity.ok().body(String.valueOf(employeeService.deleteEmployeeByName(id)));
    }
}
