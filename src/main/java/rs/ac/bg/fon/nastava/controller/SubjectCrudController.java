package rs.ac.bg.fon.nastava.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.bg.fon.nastava.model.dto.SubjectDto;
import rs.ac.bg.fon.nastava.model.entity.Subject;
import rs.ac.bg.fon.nastava.service.SubjectService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subjects")
class SubjectCrudController {

    private final SubjectService predmetService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<List<SubjectDto>> getAll() {
        List<Subject> predmeti = predmetService.findAllActive();
        List<SubjectDto> predmetiDtos = predmeti.stream()
                .map(SubjectDto::from)
                .toList();
        return ResponseEntity.ok(predmetiDtos);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<SubjectDto> getById(@PathVariable UUID id) {
        Optional<Subject> optionalPredmet = predmetService.findActiveById(id);
        return optionalPredmet.map(p -> ResponseEntity.ok(SubjectDto.from(p)))
                .orElseThrow(() -> new EntityNotFoundException("Predmet sa datim identifikatorom '%s' nije pronađen.".formatted(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectDto> create(@RequestBody SubjectDto predmetDto) {
        Subject predmet = predmetDto.toEntity();
        predmet.setId(null);
        Subject savedPredmet = predmetService.save(predmet);
        SubjectDto responseDto = SubjectDto.from(savedPredmet);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectDto> update(@PathVariable UUID id, @RequestBody SubjectDto predmetDto) {
        Subject predmet = predmetDto.toEntity();
        Subject updatedPredmet = predmetService.update(id, predmet);
        SubjectDto responseDto = SubjectDto.from(updatedPredmet);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        predmetService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}