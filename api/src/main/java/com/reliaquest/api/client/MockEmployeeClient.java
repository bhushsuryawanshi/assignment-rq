package com.reliaquest.api.client;

import com.reliaquest.api.model.CreateMockEmployeeInput;
import com.reliaquest.api.model.DeleteMockEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.MockResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "employee-service", url = "${employee.service.url:http://localhost:8112}")
public interface MockEmployeeClient {

    @GetMapping("/api/v1/employee")
    MockResponse<List<Employee>> getEmployees();

    @GetMapping("/api/v1/employee/{id}")
    MockResponse<Employee> getEmployee(@PathVariable("id") String id);

    @PostMapping("/api/v1/employee")
    MockResponse<Employee> createEmployee(@RequestBody CreateMockEmployeeInput input);

    @DeleteMapping("/api/v1/employee")
    MockResponse<Boolean> deleteEmployee(@RequestBody DeleteMockEmployeeInput input);
}
