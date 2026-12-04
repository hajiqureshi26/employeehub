package com.employeehub.api;

import com.employeehub.domain.AppUser;
import com.employeehub.repository.DepartmentRepository;
import com.employeehub.repository.EmployeeRepository;
import com.employeehub.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository users;
    @Autowired EmployeeRepository employees;
    @Autowired DepartmentRepository departments;
    @Autowired PasswordEncoder encoder;

    @BeforeEach void cleanDatabase() {
        employees.deleteAll();
        departments.deleteAll();
        users.deleteAll();
    }

    @Test void authenticatedCrudValidationDashboardAndDepartmentConstraint() throws Exception {
        String email = "api-" + UUID.randomUUID() + "@example.local";
        users.save(new AppUser(email, encoder.encode("api-test-password"), "ADMIN"));
        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApiDtos.LoginRequest(email, "api-test-password"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty()).andReturn();
        String token = objectMapper.readTree(login.getResponse().getContentAsString()).get("token").asText();

        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.openapi").exists());

        mvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());

        MvcResult departmentResponse = mvc.perform(post("/api/departments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Quality\",\"description\":\"Quality engineering\"}"))
                .andExpect(status().isOk()).andReturn();
        long departmentId = objectMapper.readTree(departmentResponse.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/employees").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"Test\",\"email\":\"bad-email\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors").exists());

        String employeeJson = """
                {"firstName":"Riley","lastName":"Morgan","email":"riley.morgan@example.local",
                 "phone":"555-0140","jobTitle":"QA Engineer","departmentId":%d,
                 "salary":88000.00,"joiningDate":"%s","status":"ACTIVE"}
                """.formatted(departmentId, LocalDate.now());
        MvcResult employeeResponse = mvc.perform(post("/api/employees").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(employeeJson))
                .andExpect(status().isOk()).andExpect(jsonPath("$.employeeCode").isNotEmpty()).andReturn();
        long employeeId = objectMapper.readTree(employeeResponse.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(get("/api/employees").header("Authorization", "Bearer " + token).param("search", "Riley"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].departmentName").value("Quality"));
        mvc.perform(get("/api/employees/{id}", employeeId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("riley.morgan@example.local"));
        mvc.perform(get("/api/dashboard/stats").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalEmployees").value(1))
                .andExpect(jsonPath("$.activeEmployees").value(1)).andExpect(jsonPath("$.totalDepartments").value(1));
        mvc.perform(get("/api/dashboard/status-distribution").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].employeeCount").value(1));

        users.save(new AppUser("riley.morgan@example.local", encoder.encode("employee-test-password"),
                "EMPLOYEE", employees.findById(employeeId).orElseThrow()));
        MvcResult employeeLogin = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApiDtos.LoginRequest(
                                "riley.morgan@example.local", "employee-test-password"))))
                .andExpect(status().isOk()).andReturn();
        String employeeToken = objectMapper.readTree(employeeLogin.getResponse().getContentAsString()).get("token").asText();
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.employeeProfile.email").value("riley.morgan@example.local"));
        mvc.perform(get("/api/dashboard/stats").header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.recentEmployees").isEmpty());
        mvc.perform(get("/api/employees").header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/departments").header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Restricted\",\"description\":\"Must be admin\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/employees/{id}", employeeId).header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/departments/{id}", departmentId).header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/employees/{id}", employeeId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/departments/{id}", departmentId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }
}
