package com.reliaquest.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.reliaquest.api.ApiApplication;
import com.reliaquest.api.model.CreateMockEmployeeInput;
import com.reliaquest.api.model.Employee;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(
        classes = {ApiApplication.class},
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EmployeeControllerTest {

    @RegisterExtension
    static WireMockExtension mockEmployeeService = WireMockExtension.newInstance()
            .options(WireMockConfiguration.options().port(8112))
            .build();

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private Employee testEmployee;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("employee.service.url", () -> "http://localhost:8112");
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        testEmployee = createTestEmployee();
    }

    @Test
    void getAllEmployees_ShouldReturnEmployees() throws Exception {
        // Given
        List<Employee> employees = Collections.singletonList(testEmployee);
        stubRequest("GET", "/api/v1/employee", null, 200, createResponseWrapper(employees));

        // When & Then
        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[0].salary").value(50000))
                .andExpect(jsonPath("$[0].age").value(30))
                .andExpect(jsonPath("$[0].title").value("Software Engineer"))
                .andExpect(jsonPath("$[0].email").value("john.doe@company.com"));
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() throws Exception {
        // Given
        stubRequest("GET", "/api/v1/employee/" + testEmployee.getId(), null, 200, createResponseWrapper(testEmployee));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/" + testEmployee.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.salary").value(50000))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.title").value("Software Engineer"))
                .andExpect(jsonPath("$.email").value("john.doe@company.com"));
    }

    @Test
    void getEmployeeById_WhenEmployeeNotFound_ShouldReturn404() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        stubRequest(
                "GET",
                "/api/v1/employee/" + nonExistentId,
                null,
                404,
                "{\"data\":null,\"message\":\"Employee not found\"}");

        // When & Then
        mockMvc.perform(get("/api/v1/employee/" + nonExistentId)).andExpect(status().isNotFound());
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnFilteredEmployees() throws Exception {
        // Given
        List<Employee> employees = Collections.singletonList(testEmployee);
        stubRequest("GET", "/api/v1/employee", null, 200, createResponseWrapper(employees));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/search/John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"));
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnHighestSalary() throws Exception {
        // Given
        Employee highSalaryEmployee =
                createEmployee("Alice Brown", 60000, 35, "Senior Engineer", "alice.brown@company.com");
        List<Employee> employees = Arrays.asList(testEmployee, highSalaryEmployee);
        stubRequest("GET", "/api/v1/employee", null, 200, createResponseWrapper(employees));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("60000"));
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnTopEarners() throws Exception {
        // Given
        Employee employee1 = createEmployee("Alice Brown", 60000, 35, "Senior Engineer", "alice.brown@company.com");
        Employee employee2 = createEmployee("Jane Smith", 55000, 28, "Engineer", "jane.smith@company.com");
        Employee employee3 = createEmployee("Bob Johnson", 52000, 32, "Developer", "bob.johnson@company.com");

        List<Employee> employees = Arrays.asList(testEmployee, employee1, employee2, employee3);
        stubRequest("GET", "/api/v1/employee", null, 200, createResponseWrapper(employees));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Alice Brown"))
                .andExpect(jsonPath("$[1]").value("Jane Smith"))
                .andExpect(jsonPath("$[2]").value("Bob Johnson"))
                .andExpect(jsonPath("$[3]").value("John Doe"));
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() throws Exception {
        // Given
        CreateMockEmployeeInput input = createEmployeeInput("New Employee", 75000, 30, "Software Engineer");
        Employee createdEmployee =
                createEmployee("New Employee", 75000, 30, "Software Engineer", "new.employee@company.com");
        stubRequest("POST", "/api/v1/employee", input.getName(), 200, createResponseWrapper(createdEmployee));

        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Employee"))
                .andExpect(jsonPath("$.salary").value(75000))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.title").value("Software Engineer"))
                .andExpect(jsonPath("$.email").value("new.employee@company.com"));
    }

    @Test
    void deleteEmployeeById_ShouldReturnEmployeeName() throws Exception {
        // Given
        stubRequest("GET", "/api/v1/employee/" + testEmployee.getId(), null, 200, createResponseWrapper(testEmployee));
        stubRequest("DELETE", "/api/v1/employee", testEmployee.getName(), 200, createResponseWrapper(true));

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/" + testEmployee.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("John Doe"));
    }

    @Test
    void deleteEmployeeById_WhenEmployeeNotFound_ShouldReturn404() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        stubRequest(
                "GET",
                "/api/v1/employee/" + nonExistentId,
                null,
                404,
                "{\"data\":null,\"message\":\"Employee not found\"}");

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/" + nonExistentId)).andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployeeById_WhenDeleteFails_ShouldReturn500() throws Exception {
        // Given
        stubRequest("GET", "/api/v1/employee/" + testEmployee.getId(), null, 200, createResponseWrapper(testEmployee));
        stubRequest("DELETE", "/api/v1/employee", testEmployee.getName(), 200, createResponseWrapper(false));

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/" + testEmployee.getId())).andExpect(status().isInternalServerError());
    }

    @Test
    void getAllEmployees_WhenServiceError_ShouldReturn500() throws Exception {
        // Given
        stubRequest("GET", "/api/v1/employee", null, 500, "{\"error\":\"Internal Server Error\"}");

        // When & Then
        mockMvc.perform(get("/api/v1/employee")).andExpect(status().isInternalServerError());
    }

    @Test
    void getEmployeeById_WhenServiceError_ShouldReturn500() throws Exception {
        // Given
        stubRequest(
                "GET", "/api/v1/employee/" + testEmployee.getId(), null, 500, "{\"error\":\"Internal Server Error\"}");

        // When & Then
        mockMvc.perform(get("/api/v1/employee/" + testEmployee.getId())).andExpect(status().isInternalServerError());
    }

    @Test
    void createEmployee_WhenServiceError_ShouldReturn500() throws Exception {
        // Given
        CreateMockEmployeeInput input = createEmployeeInput("New Employee", 75000, 30, "Software Engineer");
        stubRequest("POST", "/api/v1/employee", null, 500, "{\"error\":\"Internal Server Error\"}");

        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isInternalServerError());
    }

    // Helper methods for creating test data
    private Employee createTestEmployee() {
        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());
        employee.setName("John Doe");
        employee.setSalary(50000);
        employee.setAge(30);
        employee.setTitle("Software Engineer");
        employee.setEmail("john.doe@company.com");
        return employee;
    }

    private Employee createEmployee(String name, Integer salary, Integer age, String title, String email) {
        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());
        employee.setName(name);
        employee.setSalary(salary);
        employee.setAge(age);
        employee.setTitle(title);
        employee.setEmail(email);
        return employee;
    }

    private CreateMockEmployeeInput createEmployeeInput(String name, Integer salary, Integer age, String title) {
        CreateMockEmployeeInput input = new CreateMockEmployeeInput();
        input.setName(name);
        input.setSalary(salary);
        input.setAge(age);
        input.setTitle(title);
        return input;
    }

    // Unified stub method for all HTTP requests
    private void stubRequest(String method, String url, String requestBodyContent, int status, String responseBody) {
        var responseBuilder = WireMock.aResponse()
                .withStatus(status)
                .withHeader("Content-Type", "application/json")
                .withBody(responseBody);

        var requestBuilder = WireMock.urlEqualTo(url);

        switch (method.toUpperCase()) {
            case "GET":
                mockEmployeeService.stubFor(WireMock.get(requestBuilder).willReturn(responseBuilder));
                break;
            case "POST":
                var postBuilder =
                        WireMock.post(requestBuilder).withHeader("Content-Type", WireMock.equalTo("application/json"));
                if (requestBodyContent != null) {
                    postBuilder.withRequestBody(WireMock.containing(requestBodyContent));
                }
                mockEmployeeService.stubFor(postBuilder.willReturn(responseBuilder));
                break;
            case "DELETE":
                var deleteBuilder = WireMock.delete(requestBuilder)
                        .withHeader("Content-Type", WireMock.equalTo("application/json"));
                if (requestBodyContent != null) {
                    deleteBuilder.withRequestBody(WireMock.containing(requestBodyContent));
                }
                mockEmployeeService.stubFor(deleteBuilder.willReturn(responseBuilder));
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
    }

    private String createResponseWrapper(Object data) throws JsonProcessingException {
        return String.format(
                "{\"data\":%s,\"message\":\"Successfully processed request.\"}",
                data instanceof String ? data : objectMapper.writeValueAsString(data));
    }
}
