package com.employeehub.repository;
import com.employeehub.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
 boolean existsByEmailIgnoreCase(String email);
 java.util.Optional<Employee> findByEmailIgnoreCase(String email);
 boolean existsByEmailIgnoreCaseAndIdNot(String email,Long id);
 long countByStatus(EmploymentStatus status);
 long countByDepartmentId(Long id);
 List<Employee> findTop5ByOrderByCreatedAtDesc();
 @Query("select e from Employee e join e.department d where (:q is null or lower(e.firstName) like lower(concat('%',:q,'%')) or lower(e.lastName) like lower(concat('%',:q,'%')) or lower(e.email) like lower(concat('%',:q,'%')) or lower(e.employeeCode) like lower(concat('%',:q,'%'))) and (:dept is null or d.id=:dept) and (:status is null or e.status=:status)")
 Page<Employee> search(@Param("q") String q,@Param("dept") Long departmentId,@Param("status") EmploymentStatus status,Pageable pageable);
 long countByJoiningDateGreaterThanEqualAndJoiningDateLessThanEqual(LocalDate start,LocalDate end);
}
