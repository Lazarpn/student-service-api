package rs.ac.bg.fon.nastava.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.nastava.model.dto.DepartmentDto;
import rs.ac.bg.fon.nastava.model.dto.EmployeeDto;
import rs.ac.bg.fon.nastava.model.dto.EngagementDto;
import rs.ac.bg.fon.nastava.model.dto.SubjectDto;
import rs.ac.bg.fon.nastava.model.entity.Department;
import rs.ac.bg.fon.nastava.model.entity.Employee;
import rs.ac.bg.fon.nastava.model.entity.Engagement;
import rs.ac.bg.fon.nastava.model.entity.Subject;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MapperComponent {

    public <T> T mapType(Object source, Class<T> targetType) {
        if (source == null) {
            return null;
        }

        try {
            T target = targetType.getDeclaredConstructor().newInstance();



            return target;
        } catch (Exception e) {
            throw new RuntimeException("Failed to map object", e);
        }
    }

    public ResponseEntity<DepartmentDto> mapDepartment(Optional<Department> obj) throws EntityNotFoundException {
        return obj.map(k -> ResponseEntity.ok(DepartmentDto.from(k)))
                .orElseThrow(() -> new EntityNotFoundException("Katedra nije nadjena"));
    }

    public ResponseEntity<EmployeeDto> mapEmployee(Optional<Employee> obj) throws EntityNotFoundException {
        return obj.map(k -> ResponseEntity.ok(EmployeeDto.from(k)))
                .orElseThrow(() -> new EntityNotFoundException("Zaposeni nije nadjen"));
    }

    public ResponseEntity<EngagementDto> mapEngagement(Optional<Engagement> obj) throws EntityNotFoundException {
        return obj.map(k -> ResponseEntity.ok(EngagementDto.from(k)))
                .orElseThrow(() -> new EntityNotFoundException("Angazovanje nije nadjeno."));
    }

    public ResponseEntity<SubjectDto> mapSubject(Optional<Subject> obj) throws EntityNotFoundException {
        return obj.map(k -> ResponseEntity.ok(SubjectDto.from(k)))
                .orElseThrow(() -> new EntityNotFoundException("Predmet nije nadjen"));
    }
}