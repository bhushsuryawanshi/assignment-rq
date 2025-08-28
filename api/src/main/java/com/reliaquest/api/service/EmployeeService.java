package com.reliaquest.api.service;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.model.CreateMockEmployeeInput;
import com.reliaquest.api.model.DeleteMockEmployeeInput;
import com.reliaquest.api.model.Employee;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final MockEmployeeClient mockEmployeeClient;

    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees from employee service");
        try {
            return mockEmployeeClient.getEmployees().getData();
        } catch (Exception e) {
            log.error("Error fetching all employees", e);
            throw new EmployeeServiceException("Failed to fetch employees", e);
        }
    }

    public Employee getEmployeeById(String id) {
        log.info("Fetching employee with id: {}", id);
        try {
            Employee employee = mockEmployeeClient.getEmployee(id).getData();
            if (employee == null) {
                throw new EmployeeNotFoundException("Employee not found with id: " + id);
            }
            return employee;
        } catch (EmployeeNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error fetching employee with id: {}", id, e);
            throw new EmployeeServiceException("Failed to fetch employee with id: " + id, e);
        }
    }

    public Employee createEmployee(CreateMockEmployeeInput input) {
        log.info("Creating new employee: {}", input.getName());
        try {
            return mockEmployeeClient.createEmployee(input).getData();
        } catch (Exception e) {
            log.error("Error creating employee: {}", input.getName(), e);
            throw new EmployeeServiceException("Failed to create employee: " + input.getName(), e);
        }
    }

    public boolean deleteEmployee(DeleteMockEmployeeInput input) {
        log.info("Deleting employee: {}", input.getName());
        try {
            return mockEmployeeClient.deleteEmployee(input).getData();
        } catch (Exception e) {
            log.error("Error deleting employee: {}", input.getName(), e);
            throw new EmployeeServiceException("Failed to delete employee: " + input.getName(), e);
        }
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        log.info("Searching employees by name: {}", searchString);
        try {
            List<Employee> allEmployees = getAllEmployees();
            return allEmployees.stream()
                    .filter(employee -> employee.getName().toLowerCase().contains(searchString.toLowerCase()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching employees by name: {}", searchString, e);
            throw new EmployeeServiceException("Failed to search employees by name: " + searchString, e);
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        log.info("Getting highest salary of employees");
        try {
            List<Employee> allEmployees = getAllEmployees();
            return allEmployees.stream().mapToInt(Employee::getSalary).max().orElse(0);
        } catch (Exception e) {
            log.error("Error getting highest salary of employees", e);
            throw new EmployeeServiceException("Failed to get highest salary of employees", e);
        }
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Getting top ten highest earning employee names");
        try {
            List<Employee> allEmployees = getAllEmployees();
            return allEmployees.stream()
                    .sorted(Comparator.comparing(Employee::getSalary).reversed())
                    .limit(10)
                    .map(Employee::getName)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting top ten highest earning employee names", e);
            throw new EmployeeServiceException("Failed to get top ten highest earning employee names", e);
        }
    }
}
