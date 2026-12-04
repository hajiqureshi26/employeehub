package com.employeehub.api;
import com.employeehub.api.ApiDtos.*;import com.employeehub.service.DepartmentService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/departments")
public class DepartmentController {
 private final DepartmentService service;public DepartmentController(DepartmentService s){service=s;}
 @GetMapping public List<DepartmentResponse> list(){return service.list();}@GetMapping("/{id}")public DepartmentResponse get(@PathVariable Long id){return service.get(id);}
 @PostMapping public DepartmentResponse create(@Valid @RequestBody DepartmentRequest r){return service.create(r);}@PutMapping("/{id}")public DepartmentResponse update(@PathVariable Long id,@Valid @RequestBody DepartmentRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}")public org.springframework.http.ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return org.springframework.http.ResponseEntity.noContent().build();}
}
