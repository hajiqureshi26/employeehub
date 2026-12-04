package com.employeehub.service;
import com.employeehub.api.ApiDtos.*;import com.employeehub.domain.EmploymentStatus;import com.employeehub.repository.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.time.*;
@Service @Transactional(readOnly=true)
public class DashboardService {
 private final EmployeeRepository employees;private final DepartmentRepository departments;private final EmployeeService employeeService;
 public DashboardService(EmployeeRepository e,DepartmentRepository d,EmployeeService s){employees=e;departments=d;employeeService=s;}
 public DashboardStats stats(boolean includeRecent){var recent=includeRecent?employees.findTop5ByOrderByCreatedAtDesc().stream().map(e->employeeService.get(e.getId())).toArray(EmployeeResponse[]::new):new EmployeeResponse[0];var now=YearMonth.now();return new DashboardStats(employees.count(),employees.countByStatus(EmploymentStatus.ACTIVE),employees.countByStatus(EmploymentStatus.INACTIVE),departments.count(),employees.countByJoiningDateGreaterThanEqualAndJoiningDateLessThanEqual(now.atDay(1),now.atEndOfMonth()),recent);}
 public java.util.List<DepartmentDistribution> distribution(){return departments.findAll().stream().map(d->new DepartmentDistribution(d.getId(),d.getName(),employees.countByDepartmentId(d.getId()))).toList();}
 public java.util.List<EmploymentStatusDistribution> statusDistribution(){return java.util.Arrays.stream(EmploymentStatus.values()).map(status->new EmploymentStatusDistribution(status,employees.countByStatus(status))).toList();}
}
