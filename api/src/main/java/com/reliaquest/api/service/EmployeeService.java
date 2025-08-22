package com.reliaquest.api.service;

import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;

import java.util.List;

public interface EmployeeService {

    List<Employee> getAllEmployees();

    List<Employee> getEmployeesByNameSearch(String searchString);

    Employee getEmployeeById(String id);

    Integer getHighestSalaryOfEmployees();

    List<String> getTopTenHighestEarningEmployeeNames();

    Employee createEmployee(BaseEmployee employee);

    Boolean deleteEmployeeByName(String name);
}
