package cl.construyefacil.backend.controller;

import cl.construyefacil.backend.dto.ProgressRequest;
import cl.construyefacil.backend.model.Project;
import cl.construyefacil.backend.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/proyectos")
@RequiredArgsConstructor
@Tag(name = "Proyectos", description = "Operaciones CRUD de proyectos y registro de avances")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "Listar proyectos según el rol del usuario autenticado")
    public ResponseEntity<List<Project>> getAllProjects(Authentication authentication) {
        String email = authentication.getName();
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(projectService.getProjectsForUser(email, role));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INGENIERO')")
    @Operation(summary = "Crear un nuevo proyecto (Solo Admin o Ingeniero)")
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(project));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INGENIERO')")
    @Operation(summary = "Actualizar datos de un proyecto (Solo Admin o Ingeniero)")
    public ResponseEntity<?> updateProject(@PathVariable String id, @RequestBody Project project) {
        try {
            return ResponseEntity.ok(projectService.updateProject(id, project));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un proyecto (Solo Admin)")
    public ResponseEntity<?> deleteProject(@PathVariable String id) {
        try {
            projectService.deleteProject(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/avance")
    @PreAuthorize("hasAnyRole('ADMIN', 'JEFE', 'INGENIERO')")
    @Operation(summary = "Registrar avance porcentual en terreno")
    public ResponseEntity<?> addProgress(@PathVariable String id, @RequestBody ProgressRequest request) {
        try {
            Project updated = projectService.addProgress(id, request.getProgress());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}