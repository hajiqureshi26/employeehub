package com.employeehub.repository;
import com.employeehub.domain.Department;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department,Long> { boolean existsByNameIgnoreCase(String name); }
