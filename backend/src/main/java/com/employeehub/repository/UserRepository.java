package com.employeehub.repository;
import com.employeehub.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<AppUser,Long> {
 Optional<AppUser> findByEmailIgnoreCase(String email);
 Optional<AppUser> findByEmployeeId(Long employeeId);
 boolean existsByEmailIgnoreCaseAndIdNot(String email,Long id);
}
