package rs.ac.bg.fon.nastava.model.dto;

import rs.ac.bg.fon.nastava.model.entity.Department;
import rs.ac.bg.fon.nastava.model.entity.Employee;
import rs.ac.bg.fon.nastava.model.entity.EmployeeTitle;

import java.time.LocalDateTime;
import java.util.UUID;

public record EmployeeDto(
        UUID id,
        String ime,
        String prezime,
        String email,
        LocalDateTime datumZaposlenja,
        UUID katedraId,
        String jmbg,
        EmployeeTitle zvanje
        ) {

    public static EmployeeDto from(Employee zaposleni) {
        return new EmployeeDto(
                zaposleni.getId(),
                zaposleni.getIme(),
                zaposleni.getPrezime(),
                zaposleni.getEmail(),
                zaposleni.getDatumZaposlenja(),
                zaposleni.getKatedra() != null ? zaposleni.getKatedra().getId() : null,
                zaposleni.getJmbg(),
                zaposleni.getZvanje()
        );
    }

    public Employee toEntity() {
        Employee zaposleni = new Employee();
        zaposleni.setId(id);
        zaposleni.setIme(ime);
        zaposleni.setPrezime(prezime);
        zaposleni.setEmail(email);
        zaposleni.setDatumZaposlenja(datumZaposlenja);

        if (katedraId != null) {
            Department k = new Department();
            k.setId(katedraId);
            zaposleni.setKatedra(k);
        }

        zaposleni.setJmbg(jmbg);
        zaposleni.setZvanje(zvanje);

        return zaposleni;
    }
}