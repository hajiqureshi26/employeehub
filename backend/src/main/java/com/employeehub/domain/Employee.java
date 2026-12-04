package com.employeehub.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

@Entity @Table(name="employees")
public class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="employee_code", nullable=false, unique=true, length=30) private String employeeCode;
    @Column(name="first_name", nullable=false, length=80) private String firstName;
    @Column(name="last_name", nullable=false, length=80) private String lastName;
    @Column(nullable=false, unique=true, length=190) private String email;
    @Column(length=30) private String phone;
    @Column(name="job_title", nullable=false, length=120) private String jobTitle;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="department_id", nullable=false) private Department department;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal salary;
    @Column(name="joining_date", nullable=false) private LocalDate joiningDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private EmploymentStatus status;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", insertable=false, updatable=false) private Instant updatedAt;
    protected Employee() {}
    public Employee(String code,String first,String last,String email,String phone,String title,Department dept,BigDecimal salary,LocalDate joined,EmploymentStatus status){
        this.employeeCode=code;this.firstName=first;this.lastName=last;this.email=email;this.phone=phone;this.jobTitle=title;this.department=dept;this.salary=salary;this.joiningDate=joined;this.status=status;
    }
    public void update(String first,String last,String email,String phone,String title,Department dept,BigDecimal salary,LocalDate joined,EmploymentStatus status){
        this.firstName=first;this.lastName=last;this.email=email;this.phone=phone;this.jobTitle=title;this.department=dept;this.salary=salary;this.joiningDate=joined;this.status=status;
    }
    public Long getId(){return id;} public String getEmployeeCode(){return employeeCode;} public String getFirstName(){return firstName;} public String getLastName(){return lastName;}
    public String getEmail(){return email;} public String getPhone(){return phone;} public String getJobTitle(){return jobTitle;} public Department getDepartment(){return department;}
    public BigDecimal getSalary(){return salary;} public LocalDate getJoiningDate(){return joiningDate;} public EmploymentStatus getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
