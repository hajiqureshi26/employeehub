package com.employeehub.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="departments")
public class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=100) private String name;
    @Column(length=500) private String description;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", insertable=false, updatable=false) private Instant updatedAt;
    protected Department() {}
    public Department(String name, String description) { this.name=name; this.description=description; }
    public Long getId(){return id;} public String getName(){return name;} public String getDescription(){return description;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public void update(String name,String description){this.name=name;this.description=description;}
}
