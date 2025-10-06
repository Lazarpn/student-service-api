package rs.ac.bg.fon.nastava.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.nastava.model.entity.Subject;
import rs.ac.bg.fon.nastava.repo.EngagementRepo;
import rs.ac.bg.fon.nastava.repo.SubjectRepo;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepo predmetRepo;
    private final EngagementRepo angazovanjeRepo;

    public List<Subject> findAll() {
        return predmetRepo.findAll();
    }

    public List<Subject> findAllActive() {
        return predmetRepo.findByDeletedAtIsNull();
    }

    public Optional<Subject> findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        return predmetRepo.findById(id);
    }

    public Optional<Subject> findActiveById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        return predmetRepo.findByIdAndDeletedAtIsNull(id);
    }

    public Subject save(Subject predmet) {
        validateSubject(predmet);
        validateUniqueConstraints(predmet);
        predmet.setDeletedAt(null);
        return predmetRepo.save(predmet);
    }

    public Subject update(UUID id, Subject predmet) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        Optional<Subject> existing = predmetRepo.findByIdAndDeletedAtIsNull(id);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Aktivni predmet sa ID " + id + " nije pronađen");
        }
        predmet.setId(id);
        predmet.setDeletedAt(null);
        validateSubject(predmet);
        validateUniqueConstraints(predmet);
        return predmetRepo.save(predmet);
    }

    public void deleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        Optional<Subject> predmet = predmetRepo.findByIdAndDeletedAtIsNull(id);
        if (predmet.isEmpty()) {
            throw new IllegalArgumentException("Aktivni predmet sa ID " + id + " nije pronađen");
        }

        boolean hasAngazovanja = angazovanjeRepo.existsByPredmetId(id);
        if (hasAngazovanja) {
            throw new IllegalStateException("Predmet ne može biti obrisan jer ima aktivna angažovanja.");
        }

        Subject entity = predmet.get();
        entity.setDeletedAt(OffsetDateTime.now());
        predmetRepo.save(entity);
    }

    public void hardDeleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        if (!predmetRepo.existsById(id)) {
            throw new IllegalArgumentException("Predmet sa ID " + id + " nije pronađen");
        }
        predmetRepo.deleteById(id);
    }

    private void validateSubject(Subject predmet) {
        if (predmet == null) {
            throw new IllegalArgumentException("Predmet ne može biti null");
        }
        if (predmet.getNaziv() == null || predmet.getNaziv().trim().isEmpty()) {
            throw new IllegalArgumentException("Naziv ne može biti null ili prazan");
        }
        if (predmet.getSifra() == null || predmet.getSifra().trim().isEmpty()) {
            throw new IllegalArgumentException("Šifra ne može biti null ili prazna");
        }
        if (predmet.getEspb() == null || predmet.getEspb() <= 0) {
            throw new IllegalArgumentException("ESPB mora biti pozitivan broj");
        }
        if (predmet.getEspb() > 20) {
            throw new IllegalArgumentException("ESPB ne može biti veći od 20");
        }
        if (predmet.getNaziv().length() > 255) {
            throw new IllegalArgumentException("Naziv ne može biti duži od 255 karaktera");
        }
        if (predmet.getSifra().length() > 50) {
            throw new IllegalArgumentException("Šifra ne može biti duža od 50 karaktera");
        }
    }

    private void validateUniqueConstraints(Subject predmet) {
        Optional<Subject> existingBySifra = predmetRepo.findBySifraAndDeletedAtIsNull(predmet.getSifra());
        if (existingBySifra.isPresent() && !existingBySifra.get().getId().equals(predmet.getId())) {
            throw new IllegalArgumentException("Predmet sa tom šifrom već postoji");
        }

        Optional<Subject> existingByNaziv = predmetRepo.findByNazivAndDeletedAtIsNull(predmet.getNaziv());
        if (existingByNaziv.isPresent() && !existingByNaziv.get().getId().equals(predmet.getId())) {
            throw new IllegalArgumentException("Predmet sa tim nazivom već postoji");
        }
    }
}