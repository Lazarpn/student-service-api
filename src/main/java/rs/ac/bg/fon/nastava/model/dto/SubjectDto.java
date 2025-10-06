package rs.ac.bg.fon.nastava.model.dto;

import rs.ac.bg.fon.nastava.model.entity.Department;
import rs.ac.bg.fon.nastava.model.entity.Subject;

import java.util.UUID;

public record SubjectDto(
        UUID id,
        String naziv,
        Integer espb,
        String sifra,
        UUID katedraId
) {

    public static SubjectDto from(Subject predmet) {
        return new SubjectDto(
                predmet.getId(),
                predmet.getNaziv(),
                predmet.getEspb(),
                predmet.getSifra(),
                predmet.getKatedra() != null ? predmet.getKatedra().getId() : null
        );
    }

    public Subject toEntity() {
        Subject predmet = new Subject();
        predmet.setId(id);
        predmet.setNaziv(naziv);
        predmet.setEspb(espb);
        predmet.setSifra(sifra);

        if (katedraId != null) {
            Department k = new Department();
            k.setId(katedraId);
            predmet.setKatedra(k);
        }

        return predmet;
    }
}