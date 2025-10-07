package rs.ac.bg.fon.nastava.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.nastava.model.entity.Department;
import rs.ac.bg.fon.nastava.repo.DepartmentRepo;
import rs.ac.bg.fon.nastava.repo.EmployeeRepo;
import rs.ac.bg.fon.nastava.repo.SubjectRepo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepo katedraRepo;
    private final SubjectRepo subjectRepo;      // ✅ Add this
    private final EmployeeRepo employeeRepo;

    public List<Department> findAll() {
        return katedraRepo.findAll();
    }

    public Optional<Department> findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        return katedraRepo.findById(id);
    }

    public Department save(Department katedra) {
        validateDepartment(katedra);
        validateUniqueConstraints(katedra);
        return katedraRepo.save(katedra);
    }

    public Department update(UUID id, Department katedra) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        if (!katedraRepo.existsById(id)) {
            throw new IllegalArgumentException("Katedra sa ID " + id + " nije pronađena");
        }
        katedra.setId(id);
        validateDepartment(katedra);
        validateUniqueConstraints(katedra);
        return katedraRepo.save(katedra);
    }

    public void deleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        if (!katedraRepo.existsById(id)) {
            throw new IllegalArgumentException("Katedra sa ID " + id + " nije pronađena");
        }

        boolean hasEmployees = employeeRepo.existsByKatedraId(id);
        if (hasEmployees) {
            throw new IllegalStateException("Katedra ne može biti obrisana jer postoje zaposleni koji su povezani sa njom.");
        }

        boolean hasSubjects = subjectRepo.existsByKatedraId(id);
        if (hasSubjects) {
            throw new IllegalStateException("Katedra ne može biti obrisana jer postoje predmeti koji su povezani sa njom.");
        }

        katedraRepo.deleteById(id);
    }

    private void validateDepartment(Department katedra) {
        if (katedra == null) {
            throw new IllegalArgumentException("Katedra ne može biti null");
        }
        if (katedra.getNaziv() == null || katedra.getNaziv().trim().isEmpty()) {
            throw new IllegalArgumentException("Naziv ne može biti null ili prazan");
        }
        if (katedra.getSifra() == null || katedra.getSifra().trim().isEmpty()) {
            throw new IllegalArgumentException("Šifra ne može biti null ili prazna");
        }
        if (katedra.getNaziv().length() > 255) {
            throw new IllegalArgumentException("Naziv ne može biti duži od 255 karaktera");
        }
        if (katedra.getSifra().length() > 50) {
            throw new IllegalArgumentException("Šifra ne može biti duža od 50 karaktera");
        }
    }

    private void validateUniqueConstraints(Department katedra) {
        Optional<Department> existingBySifra = katedraRepo.findBySifra(katedra.getSifra());
        if (existingBySifra.isPresent() && !existingBySifra.get().getId().equals(katedra.getId())) {
            throw new IllegalArgumentException("Katedra sa tom šifrom već postoji");
        }
    }
}