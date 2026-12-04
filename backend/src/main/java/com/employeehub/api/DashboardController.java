package com.employeehub.api;
import com.employeehub.api.ApiDtos.*;import com.employeehub.service.DashboardService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
 private final DashboardService service;public DashboardController(DashboardService s){service=s;}
 @GetMapping("/stats")public DashboardStats stats(Authentication auth){return service.stats(auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")));}@GetMapping("/department-distribution")public List<DepartmentDistribution> distribution(){return service.distribution();}@GetMapping("/status-distribution")public List<EmploymentStatusDistribution> statusDistribution(){return service.statusDistribution();}
}
