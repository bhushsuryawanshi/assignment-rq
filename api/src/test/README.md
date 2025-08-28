# API Tests Documentation

This directory contains comprehensive tests for the Employee API using WireMock for HTTP service mocking.

## Test Structure

### 1. **EmployeeControllerTest** (`controller/EmployeeControllerTest.java`)
- **Type**: Unit tests with MockMvc
- **Purpose**: Tests the controller layer in isolation
- **Mocking**: Uses `@MockBean` to mock the `EmployeeService`
- **Coverage**: All controller endpoints with various scenarios

### 2. **EmployeeServiceWireMockTest** (`service/EmployeeServiceWireMockTest.java`)
- **Type**: Integration tests with WireMock
- **Purpose**: Tests the service layer with mocked HTTP responses
- **Mocking**: Uses WireMock to simulate the external employee service
- **Coverage**: All service methods with realistic HTTP scenarios

### 3. **EmployeeControllerWireMockTest** (`controller/EmployeeControllerWireMockTest.java`)
- **Type**: End-to-end integration tests
- **Purpose**: Tests the complete flow from controller to external service
- **Mocking**: Uses WireMock to simulate the external employee service
- **Coverage**: Full API contract testing

## Test Scenarios Covered

### ✅ **GET /api/v1/employee**
- Returns list of all employees
- Handles service unavailability
- Validates response format

### ✅ **GET /api/v1/employee/{id}**
- Returns specific employee by ID
- Returns 404 when employee not found
- Validates employee data structure

### ✅ **GET /api/v1/employee/search/{searchString}**
- Returns filtered employees by name
- Case-insensitive search
- Empty results handling

### ✅ **GET /api/v1/employee/highestSalary**
- Returns highest salary among all employees
- Handles empty employee list
- Validates numeric response

### ✅ **GET /api/v1/employee/topTenHighestEarningEmployeeNames**
- Returns top 10 highest earning employee names
- Sorted by salary (descending)
- Handles less than 10 employees

### ✅ **POST /api/v1/employee**
- Creates new employee
- Validates request body
- Returns created employee with generated ID

### ✅ **DELETE /api/v1/employee/{id}**
- Deletes employee by ID
- Returns employee name on success
- Returns 404 when employee not found

## Error Scenarios Tested

### 🔴 **HTTP Error Responses**
- 404 Not Found
- 503 Service Unavailable
- 500 Internal Server Error
- 502 Bad Gateway

### 🔴 **Exception Handling**
- `EmployeeNotFoundException`
- `EmployeeServiceException`
- Network connectivity issues
- Invalid JSON responses

## Running the Tests

### Prerequisites
```bash
# Ensure the project builds successfully
./gradlew api:build
```

### Run All Tests
```bash
# Run all tests in the API module
./gradlew api:test

# Run with verbose output
./gradlew api:test --info
```

### Run Specific Test Classes
```bash
# Run only unit tests
./gradlew api:test --tests "*EmployeeControllerTest"

# Run only WireMock integration tests
./gradlew api:test --tests "*WireMockTest"

# Run only service tests
./gradlew api:test --tests "*EmployeeService*"
```

### Run Tests with Coverage
```bash
# Generate test coverage report
./gradlew api:test jacocoTestReport

# View coverage report
open api/build/reports/jacoco/test/html/index.html
```

## WireMock Configuration

### Test Configuration (`config/WireMockTestConfig.java`)
- **Dynamic Port**: WireMock runs on random available port
- **Auto-start/stop**: Automatically manages WireMock server lifecycle
- **Reset Between Tests**: Clears all stubs before each test

### Application Properties (`resources/application-test.yml`)
- **Logging**: Debug level for WireMock and application
- **Service URL**: Configurable via `wiremock.port` property
- **Test Profile**: Separate configuration for test environment

## Test Data

### Mock Employee Factory
```java
private MockEmployee createMockEmployee(String name, Integer salary) {
    MockEmployee employee = new MockEmployee();
    employee.setId(UUID.randomUUID());
    employee.setName(name);
    employee.setSalary(salary);
    employee.setAge(30);
    employee.setTitle("Software Engineer");
    employee.setEmail(name.toLowerCase().replace(" ", ".") + "@company.com");
    return employee;
}
```

### JSON Response Builder
```java
private String createJsonResponse(Response<?> response) {
    return "{\"data\":" + createJsonData(response.data()) + 
           ",\"status\":\"" + response.status().getValue() + "\"}";
}
```

## Best Practices

### ✅ **Test Organization**
- Clear test method names following `methodName_scenario_expectedResult` pattern
- Given-When-Then structure for readability
- Proper setup and teardown

### ✅ **Mocking Strategy**
- WireMock for HTTP service simulation
- Mockito for service layer mocking
- Realistic response data and error scenarios

### ✅ **Assertions**
- HTTP status code validation
- JSON response structure validation
- Business logic validation
- Exception handling validation

### ✅ **Test Isolation**
- Each test is independent
- WireMock server reset between tests
- No shared state between test methods

## Troubleshooting

### Common Issues

1. **Port Conflicts**
   ```bash
   # Check if port is in use
   lsof -i :8080
   
   # Kill process if needed
   kill -9 <PID>
   ```

2. **WireMock Not Starting**
   ```bash
   # Check WireMock logs
   ./gradlew api:test --debug
   ```

3. **Test Failures**
   ```bash
   # Run specific failing test
   ./gradlew api:test --tests "*TestClass.testMethod" --info
   ```

### Debug Mode
```bash
# Enable debug logging
./gradlew api:test -Dlogging.level.com.reliaquest=DEBUG
```

## Continuous Integration

These tests are designed to run in CI/CD pipelines:

```yaml
# Example GitHub Actions step
- name: Run API Tests
  run: ./gradlew api:test
```

The tests are:
- ✅ **Fast**: Complete in under 30 seconds
- ✅ **Reliable**: No external dependencies
- ✅ **Isolated**: No shared state or side effects
- ✅ **Comprehensive**: Cover all endpoints and error scenarios



