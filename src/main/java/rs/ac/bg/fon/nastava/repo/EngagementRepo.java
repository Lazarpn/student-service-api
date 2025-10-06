package rs.ac.bg.fon.nastava.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.fon.nastava.model.entity.Engagement;
import rs.ac.bg.fon.nastava.model.entity.TeachingForm;

import java.util.List;
import java.util.UUID;

public interface EngagementRepo extends JpaRepository<Engagement, UUID> {
    List<Engagement> findByPredmet_Id(UUID predmetId);

    List<Engagement> findByZaposleni_Id(UUID zaposleniId);

    List<Engagement> findByZaposleni_IdAndPredmet_IdAndUloga(UUID zaposleniId, UUID predmetId, TeachingForm uloga);

    boolean existsByZaposleniId(UUID employeeId);
    boolean existsByPredmetId(UUID subjectId);

    List<Engagement> findByZaposleni_IdAndPredmet_IdAndUlogaAndAkademskaGodina(
            UUID zaposleniId,
            UUID predmetId,
            TeachingForm uloga,
            Integer akademskaGodina
    );

    List<Engagement> findByZaposleni_IdAndAkademskaGodina(
            UUID zaposleniId,
            Integer akademskaGodina
    );
}
