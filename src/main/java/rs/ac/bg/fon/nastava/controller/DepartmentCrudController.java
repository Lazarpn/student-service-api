package rs.ac.bg.fon.nastava.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.bg.fon.nastava.model.dto.DepartmentDto;
import rs.ac.bg.fon.nastava.model.entity.Department;
import rs.ac.bg.fon.nastava.service.DepartmentService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/departments")
class DepartmentCrudController {

    private final DepartmentService katedraService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<List<DepartmentDto>> getAll() {
        List<Department> katedre = katedraService.findAll();
        List<DepartmentDto> katedreDtos = katedre.stream()
                .map(DepartmentDto::from)
                .toList();
        return ResponseEntity.ok(katedreDtos);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<DepartmentDto> getById(@PathVariable UUID id) {
        Optional<Department> optionalKatedra = katedraService.findById(id);
        return optionalKatedra.map(k -> ResponseEntity.ok(DepartmentDto.from(k)))
                .orElseThrow(() -> new EntityNotFoundException("Katedra sa datim identifikatorom '%s' nije pronađena.".formatted(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentDto> create(@RequestBody DepartmentDto katedraDto) {
        Department katedra = katedraDto.toEntity();
        katedra.setId(null); // Ensure new entity creation
        Department savedKatedra = katedraService.save(katedra);
        DepartmentDto responseDto = DepartmentDto.from(savedKatedra);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentDto> update(@PathVariable UUID id, @RequestBody DepartmentDto katedraDto) {
        Department katedra = katedraDto.toEntity();
        Department updatedKatedra = katedraService.update(id, katedra);
        DepartmentDto responseDto = DepartmentDto.from(updatedKatedra);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        katedraService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
