package rs.ac.bg.fon.nastava.model.dto;

import rs.ac.bg.fon.nastava.model.entity.Department;

import java.util.UUID;

public record DepartmentDto(
        UUID id,
        String naziv,
        String sifra
) {

    public static DepartmentDto from(Department katedra) {
        return new DepartmentDto(katedra.getId(), katedra.getNaziv(), katedra.getSifra());
    }

    public Department toEntity() {
        return new Department(id, naziv, sifra);
    }
}
