package com.employeehub.service;

import com.employeehub.api.ApiDtos.*;
import com.employeehub.domain.*;
import com.employeehub.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class EmployeeService {
 private final EmployeeRepository employees; private final DepartmentRepository departments; private final UserRepository users;
 public EmployeeService(EmployeeRepository employees,DepartmentRepository departments,UserRepository users){this.employees=employees;this.departments=departments;this.users=users;}
 private EmployeeResponse dto(Employee e){var d=e.getDepartment();return new EmployeeResponse(e.getId(),e.getEmployeeCode(),e.getFirstName(),e.getLastName(),e.getEmail(),e.getPhone(),e.getJobTitle(),d.getId(),d.getName(),e.getSalary(),e.getJoiningDate(),e.getStatus(),e.getCreatedAt(),e.getUpdatedAt());}
 @Transactional(readOnly=true) public Page<EmployeeResponse> list(String q,Long dept,EmploymentStatus status,Pageable page){return employees.search(q==null||q.isBlank()?null:q.trim(),dept,status,page).map(this::dto);}
 @Transactional(readOnly=true) public EmployeeResponse get(Long id){return dto(employees.findById(id).orElseThrow(()->new NotFoundException("Employee not found")));}
 public EmployeeResponse create(EmployeeRequest r){if(employees.existsByEmailIgnoreCase(r.email()))throw new ConflictException("An employee with this email already exists");var e=new Employee("EH-"+java.util.UUID.randomUUID().toString().substring(0,8).toUpperCase(),r.firstName().trim(),r.lastName().trim(),r.email().trim().toLowerCase(),r.phone(),r.jobTitle().trim(),department(r.departmentId()),r.salary(),r.joiningDate(),r.status());return dto(employees.save(e));}
 public EmployeeResponse update(Long id,EmployeeRequest r){var e=employees.findById(id).orElseThrow(()->new NotFoundException("Employee not found"));if(employees.existsByEmailIgnoreCaseAndIdNot(r.email(),id))throw new ConflictException("An employee with this email already exists");String normalizedEmail=r.email().trim().toLowerCase();users.findByEmployeeId(id).ifPresent(u->{if(!u.getEmail().equalsIgnoreCase(normalizedEmail)&&users.existsByEmailIgnoreCaseAndIdNot(normalizedEmail,u.getId()))throw new ConflictException("An account with this email already exists");u.updateEmail(normalizedEmail);});e.update(r.firstName().trim(),r.lastName().trim(),normalizedEmail,r.phone(),r.jobTitle().trim(),department(r.departmentId()),r.salary(),r.joiningDate(),r.status());return dto(e);}
 public void delete(Long id){if(!employees.existsById(id))throw new NotFoundException("Employee not found");users.findByEmployeeId(id).ifPresent(users::delete);employees.deleteById(id);}
 private Department department(Long id){return departments.findById(id).orElseThrow(()->new NotFoundException("Department not found"));}
}
