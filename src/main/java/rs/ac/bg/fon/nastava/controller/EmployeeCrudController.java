package rs.ac.bg.fon.nastava.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.bg.fon.nastava.model.dto.EmployeeDto;
import rs.ac.bg.fon.nastava.model.entity.Employee;
import rs.ac.bg.fon.nastava.service.EmployeeService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
class EmployeeCrudController {

    private final EmployeeService zaposleniService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<List<EmployeeDto>> getAll() {
        List<Employee> zaposleni = zaposleniService.findAllActive();
        List<EmployeeDto> zaposleniDtos = zaposleni.stream()
                .map(EmployeeDto::from)
                .toList();
        return ResponseEntity.ok(zaposleniDtos);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<EmployeeDto> getById(@PathVariable UUID id) {
        Optional<Employee> optionalZaposleni = zaposleniService.findActiveById(id);
        return optionalZaposleni.map(z -> ResponseEntity.ok(EmployeeDto.from(z)))
                .orElseThrow(() -> new EntityNotFoundException("Zaposleni sa datim identifikatorom '%s' nije pronađen.".formatted(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeDto> create(@RequestBody EmployeeDto zaposleniDto) {
        Employee zaposleni = zaposleniDto.toEntity();
        zaposleni.setId(null);
        Employee savedZaposleni = zaposleniService.save(zaposleni);
        EmployeeDto responseDto = EmployeeDto.from(savedZaposleni);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeDto> update(@PathVariable UUID id, @RequestBody EmployeeDto zaposleniDto) {
        Employee zaposleni = zaposleniDto.toEntity();
        Employee updatedZaposleni = zaposleniService.update(id, zaposleni);
        EmployeeDto responseDto = EmployeeDto.from(updatedZaposleni);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        zaposleniService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}