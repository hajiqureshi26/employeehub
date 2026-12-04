package com.employeehub.domain;

import jakarta.persistence.*;

@Entity @Table(name="users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=190) private String email;
    @Column(name="password_hash",nullable=false) private String passwordHash;
    @Column(nullable=false,length=20) private String role;
    @Column(nullable=false) private boolean enabled=true;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="employee_id", unique=true) private Employee employee;
    protected AppUser() {}
    public AppUser(String email,String passwordHash,String role){this.email=email;this.passwordHash=passwordHash;this.role=role;}
    public AppUser(String email,String passwordHash,String role,Employee employee){this(email,passwordHash,role);this.employee=employee;}
    public Long getId(){return id;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public String getRole(){return role;} public boolean isEnabled(){return enabled;} public Employee getEmployee(){return employee;}
    public void updateEmail(String email){this.email=email;}
}
