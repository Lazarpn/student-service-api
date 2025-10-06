package rs.ac.bg.fon.nastava.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.fon.nastava.model.entity.Employee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepo extends JpaRepository<Employee, UUID> {
    Optional<Employee> findByIdAndDeletedAtIsNull(UUID id);
    List<Employee> findByDeletedAtIsNull();
    Optional<Employee> findByJmbgAndDeletedAtIsNull(String jmbg);
    Optional<Employee> findByEmailAndDeletedAtIsNull(String email);
    boolean existsByKatedraId(UUID departmentId);
}
