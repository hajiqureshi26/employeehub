package com.employeehub.api;
import com.employeehub.api.ApiDtos.*;import com.employeehub.domain.EmploymentStatus;import com.employeehub.service.EmployeeService;import jakarta.validation.Valid;import org.springframework.data.domain.*;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/employees")
public class EmployeeController {
 private final EmployeeService service;public EmployeeController(EmployeeService s){service=s;}
 @GetMapping public Page<EmployeeResponse> list(@RequestParam(required=false)String search,@RequestParam(required=false)Long departmentId,@RequestParam(required=false)EmploymentStatus status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,@RequestParam(defaultValue="createdAt,desc")String sort){String[] p=sort.split(",");var direction=p.length>1&&p[1].equalsIgnoreCase("asc")?Sort.Direction.ASC:Sort.Direction.DESC;return service.list(search,departmentId,status,PageRequest.of(Math.max(page,0),Math.min(Math.max(size,1),100),Sort.by(direction,p[0])));}
 @GetMapping("/{id}")public EmployeeResponse get(@PathVariable Long id){return service.get(id);}
 @PostMapping public EmployeeResponse create(@Valid @RequestBody EmployeeRequest r){return service.create(r);}
 @PutMapping("/{id}")public EmployeeResponse update(@PathVariable Long id,@Valid @RequestBody EmployeeRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}")public org.springframework.http.ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return org.springframework.http.ResponseEntity.noContent().build();}
}
