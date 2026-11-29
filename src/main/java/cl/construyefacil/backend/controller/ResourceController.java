package cl.construyefacil.backend.controller;

import cl.construyefacil.backend.model.Resource;
import cl.construyefacil.backend.repository.ResourceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recursos")
@RequiredArgsConstructor
@Tag(name = "Recursos", description = "Catálogo de materiales, mano de obra y equipos")
@SecurityRequirement(name = "bearerAuth")
public class ResourceController {

    private final ResourceRepository resourceRepository;

    @GetMapping
    @Operation(summary = "Listar todos los recursos disponibles")
    public ResponseEntity<List<Resource>> getAllResources() {
        return ResponseEntity.ok(resourceRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INGENIERO')")
    @Operation(summary = "Agregar un recurso al catálogo")
    public ResponseEntity<Resource> createResource(@RequestBody Resource resource) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resourceRepository.save(resource));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INGENIERO')")
    @Operation(summary = "Actualizar un recurso")
    public ResponseEntity<Resource> updateResource(@PathVariable String id, @RequestBody Resource resource) {
        resource.setId(id);
        return ResponseEntity.ok(resourceRepository.save(resource));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un recurso")
    public ResponseEntity<Void> deleteResource(@PathVariable String id) {
        resourceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}