package rs.ac.bg.fon.nastava.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.fon.nastava.model.entity.Subject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubjectRepo extends JpaRepository<Subject, UUID> {
    Optional<Subject> findByIdAndDeletedAtIsNull(UUID id);
    List<Subject> findByDeletedAtIsNull();
    Optional<Subject> findBySifraAndDeletedAtIsNull(String sifra);
    Optional<Subject> findByNazivAndDeletedAtIsNull(String naziv);
    boolean existsByKatedraId(UUID departmentId);
}
