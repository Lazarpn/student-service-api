package rs.ac.bg.fon.nastava.model.dto;

import rs.ac.bg.fon.nastava.model.entity.Engagement;
import rs.ac.bg.fon.nastava.model.entity.TeachingForm;
import rs.ac.bg.fon.nastava.model.entity.Subject;
import rs.ac.bg.fon.nastava.model.entity.Employee;

import java.util.UUID;

public record EngagementDto(
        UUID id,
        Integer brojCasova,
        TeachingForm uloga,
        Integer akademskaGodina,
        UUID predmetId,
        String predmetNaziv,
        UUID zaposleniId,
        String zaposleniIme
) {

    public static EngagementDto from(Engagement angazovanje) {
        return new EngagementDto(
                angazovanje.getId(),
                angazovanje.getBrojCasova(),
                angazovanje.getUloga(),
                angazovanje.getAkademskaGodina(),
                angazovanje.getPredmet() != null ? angazovanje.getPredmet().getId() : null,
                angazovanje.getPredmet() != null ? angazovanje.getPredmet().getNaziv() : null,
                angazovanje.getZaposleni() != null ? angazovanje.getZaposleni().getId() : null,
                angazovanje.getZaposleni() != null
                        ? angazovanje.getZaposleni().getIme() + " " + angazovanje.getZaposleni().getPrezime()
                        : null
        );
    }

    public Engagement toEntity() {
        Engagement angazovanje = new Engagement();
        angazovanje.setId(id);
        angazovanje.setBrojCasova(brojCasova);
        angazovanje.setUloga(uloga);
        angazovanje.setAkademskaGodina(akademskaGodina);

        if (predmetId != null) {
            Subject p = new Subject();
            p.setId(predmetId);
            angazovanje.setPredmet(p);
        }

        if (zaposleniId != null) {
            Employee z = new Employee();
            z.setId(zaposleniId);
            angazovanje.setZaposleni(z);
        }

        return angazovanje;
    }
}