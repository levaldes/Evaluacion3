package cl.construyefacil.backend.service;

import cl.construyefacil.backend.model.Project;
import cl.construyefacil.backend.model.User;
import cl.construyefacil.backend.repository.ProjectRepository;
import cl.construyefacil.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public List<Project> getProjectsForUser(String email, String role) {
        if ("ROLE_CLIENTE".equals(role)) {
            User clientUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            return projectRepository.findByClientIgnoreCase(clientUser.getName());
        }
        return projectRepository.findAll();
    }

    public Project createProject(Project project) {
        if (project.getProgress() == null) project.setProgress(0);
        if (project.getStatus() == null) project.setStatus("Planificado");
        return projectRepository.save(project);
    }

    public Project updateProject(String id, Project updated) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        existing.setName(updated.getName());
        existing.setClient(updated.getClient());
        existing.setType(updated.getType());
        existing.setBudget(updated.getBudget());
        existing.setStatus(updated.getStatus());
        existing.setStartDate(updated.getStartDate());
        existing.setEstimatedDelivery(updated.getEstimatedDelivery());
        existing.setSummary(updated.getSummary());
        return projectRepository.save(existing);
    }

    public void deleteProject(String id) {
        if (!projectRepository.existsById(id)) {
            throw new RuntimeException("Proyecto no encontrado");
        }
        projectRepository.deleteById(id);
    }

    public Project addProgress(String id, Integer progressValue) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        if ("Planificado".equalsIgnoreCase(project.getStatus())) {
            throw new RuntimeException("Aún no es posible registrar avances en un proyecto Planificado");
        }
        if ("Entregado".equalsIgnoreCase(project.getStatus()) || "Cancelado".equalsIgnoreCase(project.getStatus())) {
            throw new RuntimeException("No se pueden registrar avances en un proyecto finalizado o cancelado");
        }

        int newProgress = project.getProgress() + progressValue;
        if (newProgress > 100) {
            throw new RuntimeException("El avance total no puede superar el 100%. Avance actual: " + project.getProgress() + "%");
        }

        project.setProgress(newProgress);
        if (newProgress == 100) {
            project.setStatus("En revisión");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es", "CL"));
        project.setLastInspection(LocalDate.now().format(formatter));

        return projectRepository.save(project);
    }
}