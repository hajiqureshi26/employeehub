package com.employeehub.service;

import com.employeehub.api.ApiDtos.*;import com.employeehub.domain.Department;import com.employeehub.repository.*;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.List;
@Service @Transactional
public class DepartmentService {
 private final DepartmentRepository departments;private final EmployeeRepository employees;
 public DepartmentService(DepartmentRepository d,EmployeeRepository e){departments=d;employees=e;}
 private DepartmentResponse dto(Department d){return new DepartmentResponse(d.getId(),d.getName(),d.getDescription(),employees.countByDepartmentId(d.getId()),d.getCreatedAt(),d.getUpdatedAt());}
 @Transactional(readOnly=true) public List<DepartmentResponse> list(){return departments.findAll(org.springframework.data.domain.Sort.by("name")).stream().map(this::dto).toList();}
 @Transactional(readOnly=true) public DepartmentResponse get(Long id){return dto(departments.findById(id).orElseThrow(()->new NotFoundException("Department not found")));}
 public DepartmentResponse create(DepartmentRequest r){if(departments.existsByNameIgnoreCase(r.name()))throw new ConflictException("Department name already exists");return dto(departments.save(new Department(r.name().trim(),r.description())));}
 public DepartmentResponse update(Long id,DepartmentRequest r){var d=departments.findById(id).orElseThrow(()->new NotFoundException("Department not found"));if(departments.findAll().stream().anyMatch(x->!x.getId().equals(id)&&x.getName().equalsIgnoreCase(r.name())))throw new ConflictException("Department name already exists");d.update(r.name().trim(),r.description());return dto(d);}
 public void delete(Long id){if(!departments.existsById(id))throw new NotFoundException("Department not found");if(employees.countByDepartmentId(id)>0)throw new ConflictException("Department has employees and cannot be deleted");departments.deleteById(id);}
}
