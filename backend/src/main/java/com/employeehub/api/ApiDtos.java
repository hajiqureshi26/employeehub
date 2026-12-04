package com.employeehub.api;

import com.employeehub.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public final class ApiDtos {
 private ApiDtos() {}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){}
 public record LoginResponse(String token,String email,String role,long expiresInMs){}
 public record AuthMeResponse(String email,String role,EmployeeResponse employeeProfile){}
 public record DepartmentRequest(@NotBlank @Size(max=100) String name,@Size(max=500) String description){}
 public record DepartmentResponse(Long id,String name,String description,long employeeCount,Instant createdAt,Instant updatedAt){}
 public record EmployeeRequest(@NotBlank @Size(max=80) String firstName,@NotBlank @Size(max=80) String lastName,@NotBlank @Email @Size(max=190) String email,@Size(max=30) String phone,@NotBlank @Size(max=120) String jobTitle,@NotNull Long departmentId,@NotNull @DecimalMin("0.0") @Digits(integer=10,fraction=2) BigDecimal salary,@NotNull LocalDate joiningDate,@NotNull EmploymentStatus status){}
 public record EmployeeResponse(Long id,String employeeCode,String firstName,String lastName,String email,String phone,String jobTitle,Long departmentId,String departmentName,BigDecimal salary,LocalDate joiningDate,EmploymentStatus status,Instant createdAt,Instant updatedAt){}
 public record DashboardStats(long totalEmployees,long activeEmployees,long inactiveEmployees,long totalDepartments,long joinedThisMonth,EmployeeResponse[] recentEmployees){}
 public record DepartmentDistribution(Long departmentId,String departmentName,long employeeCount){}
 public record EmploymentStatusDistribution(EmploymentStatus status,long employeeCount){}
}
