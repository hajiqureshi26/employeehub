package com.employeehub.config;

import com.employeehub.domain.*;
import com.employeehub.repository.DepartmentRepository;
import com.employeehub.repository.EmployeeRepository;
import com.employeehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DevelopmentSeeder {
    @Bean
    CommandLineRunner seed(
            @Value("${app.seed.enabled:false}") boolean enabled,
            @Value("${app.seed.admin-email:}") String adminEmail,
            @Value("${app.seed.admin-password:}") String adminPassword,
            @Value("${app.seed.employee-email:}") String employeeEmail,
            @Value("${app.seed.employee-password:}") String employeePassword,
            UserRepository users,
            DepartmentRepository departments,
            EmployeeRepository employees,
            PasswordEncoder encoder) {
        return args -> {
            if (!enabled) return;
            requirePassword(adminPassword, "APP_SEED_ADMIN_PASSWORD");
            users.findByEmailIgnoreCase(adminEmail).orElseGet(() ->
                    users.save(new AppUser(adminEmail, encoder.encode(adminPassword), "ADMIN")));

            if (departments.count() == 0) {
                var engineering = departments.save(new Department("Engineering", "Product and platform development"));
                var people = departments.save(new Department("People", "People operations and culture"));
                if (employees.count() == 0) {
                    employees.save(new Employee("EH-1001", "Avery", "Shah", "avery.shah@example.local",
                            "+1 555 0101", "Software Engineer", engineering, new BigDecimal("92000.00"),
                            LocalDate.now().minusMonths(8), EmploymentStatus.ACTIVE));
                    employees.save(new Employee("EH-1002", "Jordan", "Kim", "jordan.kim@example.local",
                            "+1 555 0102", "People Partner", people, new BigDecimal("78000.00"),
                            LocalDate.now().minusMonths(4), EmploymentStatus.ACTIVE));
                }
            }

            if (!employeeEmail.isBlank() || !employeePassword.isBlank()) {
                requirePassword(employeePassword, "APP_SEED_EMPLOYEE_PASSWORD");
                var employee = employees.findByEmailIgnoreCase(employeeEmail)
                        .orElseThrow(() -> new IllegalStateException("APP_SEED_EMPLOYEE_EMAIL must match a seeded employee email."));
                users.findByEmailIgnoreCase(employeeEmail).orElseGet(() ->
                        users.save(new AppUser(employeeEmail, encoder.encode(employeePassword), "EMPLOYEE", employee)));
            }
        };
    }

    private static void requirePassword(String password, String variable) {
        if (password == null || password.length() < 12) {
            throw new IllegalStateException(variable + " must contain at least 12 characters when seeding is enabled.");
        }
    }
}
