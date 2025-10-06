package rs.ac.bg.fon.nastava.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.bg.fon.nastava.model.dto.EngagementDto;
import rs.ac.bg.fon.nastava.model.entity.Engagement;
import rs.ac.bg.fon.nastava.service.EngagementService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/engagements")
class EngagementCrudController {

    private final EngagementService engagementService;

    /**
     * GET /api/engagements
     * Returns all engagements
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<List<EngagementDto>> getAll() {
        List<Engagement> engagements = engagementService.findAll();
        List<EngagementDto> dtoList = engagements.stream()
                .map(EngagementDto::from)
                .toList();
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/employees/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<List<EngagementDto>> getByEmployeeId(@PathVariable UUID id) {
        List<Engagement> engagements = engagementService.findByEmployeeId(id);
        List<EngagementDto> dtoList = engagements.stream()
                .map(EngagementDto::from)
                .toList();
        return ResponseEntity.ok(dtoList);
    }

    /**
     * GET /api/engagements/{id}
     * Returns engagement by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    public ResponseEntity<EngagementDto> getById(@PathVariable UUID id) {
        Optional<Engagement> engagement = engagementService.findById(id);
        return engagement
                .map(a -> ResponseEntity.ok(EngagementDto.from(a)))
                .orElseThrow(() ->
                        new EntityNotFoundException("Angazovanje sa ID '%s' nije pronađeno.".formatted(id))
                );
    }

    /**
     * POST /api/engagements
     * Creates a new engagement
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EngagementDto> create(@RequestBody EngagementDto dto) {
        Engagement entity = dto.toEntity();
        entity.setId(null); // Ensure new entity creation

        Engagement saved = engagementService.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(EngagementDto.from(saved));
    }

    /**
     * PUT /api/engagements/{id}
     * Updates existing engagement
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EngagementDto> update(@PathVariable UUID id, @RequestBody EngagementDto dto) {
        Engagement entity = dto.toEntity();
        Engagement updated = engagementService.update(id, entity);
        return ResponseEntity.ok(EngagementDto.from(updated));
    }

    /**
     * DELETE /api/engagements/{id}
     * Deletes engagement by ID
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        engagementService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}