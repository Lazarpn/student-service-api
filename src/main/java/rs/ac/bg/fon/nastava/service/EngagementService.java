package rs.ac.bg.fon.nastava.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.nastava.model.entity.Engagement;
import rs.ac.bg.fon.nastava.model.entity.TeachingForm;
import rs.ac.bg.fon.nastava.model.entity.Subject;
import rs.ac.bg.fon.nastava.model.entity.Employee;
import rs.ac.bg.fon.nastava.repo.EngagementRepo;
import rs.ac.bg.fon.nastava.repo.SubjectRepo;
import rs.ac.bg.fon.nastava.repo.EmployeeRepo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EngagementService {

    private final EngagementRepo angazovanjeRepo;

    private final SubjectRepo predmetRepo;

    private final EmployeeRepo zaposleniRepo;

    public List<Engagement> findAll() {
        return angazovanjeRepo.findAll();
    }

    public Optional<Engagement> findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        return angazovanjeRepo.findById(id);
    }

    public List<Engagement> findBySubjectId(UUID subjectId) {
        if (subjectId == null) {
            throw new IllegalArgumentException("ID predmeta ne može biti null");
        }
        return angazovanjeRepo.findByPredmet_Id(subjectId);
    }

    public List<Engagement> findByEmployeeId(UUID zaposleniId) {
        if (zaposleniId == null) {
            throw new IllegalArgumentException("ID zaposlenog ne može biti null");
        }
        return angazovanjeRepo.findByZaposleni_Id(zaposleniId);
    }

    public Engagement save(Engagement angazovanje) {
        validateEngagement(angazovanje);
        validateEntityReferences(angazovanje);
        validateBusinessRules(angazovanje);
        return angazovanjeRepo.save(angazovanje);
    }

    public Engagement update(UUID id, Engagement angazovanje) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        if (!angazovanjeRepo.existsById(id)) {
            throw new IllegalArgumentException("Angažovanje sa ID " + id + " nije pronađeno");
        }
        angazovanje.setId(id);
        validateEngagement(angazovanje);
        validateEntityReferences(angazovanje);
        validateBusinessRules(angazovanje);
        return angazovanjeRepo.save(angazovanje);
    }

    public void deleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID ne može biti null");
        }
        if (!angazovanjeRepo.existsById(id)) {
            throw new IllegalArgumentException("Angažovanje sa ID " + id + " nije pronađeno");
        }
        angazovanjeRepo.deleteById(id);
    }

    private void validateEngagement(Engagement angazovanje) {
        if (angazovanje == null) {
            throw new IllegalArgumentException("Angažovanje ne može biti null");
        }
        if (angazovanje.getBrojCasova() == null || angazovanje.getBrojCasova() <= 0) {
            throw new IllegalArgumentException("Broj časova mora biti pozitivan broj");
        }
        if (angazovanje.getBrojCasova() > 300) {
            throw new IllegalArgumentException("Broj časova ne može biti veći od 300");
        }
        if (angazovanje.getUloga() == null) {
            throw new IllegalArgumentException("Uloga ne može biti null");
        }
        if (angazovanje.getAkademskaGodina() == null) {
            throw new IllegalArgumentException("Akademska godina ne može biti null");
        }
    }

    private void validateEntityReferences(Engagement angazovanje) {
        if (angazovanje.getPredmet() == null || angazovanje.getPredmet().getId() == null) {
            throw new IllegalArgumentException("Referenca na predmet ne može biti null");
        }
        if (angazovanje.getZaposleni() == null || angazovanje.getZaposleni().getId() == null) {
            throw new IllegalArgumentException("Referenca na zaposlenog ne može biti null");
        }

        Optional<Subject> predmet = predmetRepo.findByIdAndDeletedAtIsNull(angazovanje.getPredmet().getId());
        if (predmet.isEmpty()) {
            throw new IllegalArgumentException("Predmet sa tim ID-jem nije pronađen ili je obrisan");
        }

        Optional<Employee> zaposleni = zaposleniRepo.findByIdAndDeletedAtIsNull(angazovanje.getZaposleni().getId());
        if (zaposleni.isEmpty()) {
            throw new IllegalArgumentException("Zaposleni sa tim ID-jem nije pronađen ili je obrisan");
        }

        angazovanje.setPredmet(predmet.get());
        angazovanje.setZaposleni(zaposleni.get());
    }

    private void validateBusinessRules(Engagement angazovanje) {
        UUID zaposleniId = angazovanje.getZaposleni().getId();
        UUID predmetId = angazovanje.getPredmet().getId();
        TeachingForm uloga = angazovanje.getUloga();
        Integer akademskaGodina = angazovanje.getAkademskaGodina();

        List<Engagement> existingAngazovanja = angazovanjeRepo
                .findByZaposleni_IdAndPredmet_IdAndUlogaAndAkademskaGodina(
                        zaposleniId, predmetId, uloga, akademskaGodina
                );

        for (Engagement existing : existingAngazovanja) {
            if (!existing.getId().equals(angazovanje.getId())) {
                throw new IllegalArgumentException(
                        "Zaposleni je već angažovan na ovom predmetu sa istom ulogom u istoj akademskoj godini"
                );
            }
        }

        List<Engagement> zaposleniAngazovanja = angazovanjeRepo
                .findByZaposleni_IdAndAkademskaGodina(zaposleniId, akademskaGodina);

        int totalHours = zaposleniAngazovanja.stream()
                .filter(a -> !a.getId().equals(angazovanje.getId()))
                .mapToInt(Engagement::getBrojCasova)
                .sum();

        totalHours += angazovanje.getBrojCasova();

        if (totalHours > 600) {
            throw new IllegalArgumentException(
                    "Ukupan broj časova za zaposlenog ne može previšiti 600 u jednoj akademskoj godini"
            );
        }
    }
}