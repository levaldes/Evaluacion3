package cl.construyefacil.backend.config;

import cl.construyefacil.backend.model.Project;
import cl.construyefacil.backend.model.Resource;
import cl.construyefacil.backend.model.User;
import cl.construyefacil.backend.repository.ProjectRepository;
import cl.construyefacil.backend.repository.ResourceRepository;
import cl.construyefacil.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ResourceRepository resourceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User(null, "admin@construyefacil.cl", passwordEncoder.encode("1234"), "Carlos Administrador", "ROLE_ADMIN"),
                    new User(null, "capataz@construyefacil.cl", passwordEncoder.encode("1234"), "Juan Capataz", "ROLE_JEFE"),
                    new User(null, "ingeniero@construyefacil.cl", passwordEncoder.encode("1234"), "Elena Ingeniera", "ROLE_INGENIERO"),
                    new User(null, "cliente@inmobiliariasur.cl", passwordEncoder.encode("1234"), "Inmobiliaria Sur", "ROLE_CLIENTE")
            ));
        }

        if (projectRepository.count() == 0) {
            projectRepository.saveAll(List.of(
                    new Project("PR001", "Edificio Residencial San Miguel", "Inmobiliaria Sur", "Vivienda", "$350.000.000", 88, "En ejecución", "15 de Enero de 2026", "15 de Octubre de 2026", "30 de Noviembre de 2026", "Se ha completado la estructura principal y la fase de instalaciones. Se ejecutan los detalles finales y terminaciones en departamentos muestra."),
                    new Project("PR002", "Ampliación Colegio Las Araucarias", "Corporación Educacional", "Obra civil", "$180.000.000", 25, "Planificado", "01 de Noviembre de 2026", "N/A", "15 de Marzo de 2027", "En proceso de preparación de terreno y logística inicial."),
                    new Project("PR003", "Oficinas Corporativas TechCenter", "TechCenter S.A.", "Comercial", "$420.000.000", 60, "En ejecución", "01 de Noviembre de 2025", "10 de Noviembre de 2026", "30 de Septiembre de 2026", "Obra gruesa terminada, iniciando climatización y fachadas."),
                    new Project("PR004", "Viviendas Sociales Los Jardines", "Municipalidad de Santiago", "Vivienda", "$280.000.000", 10, "Planificado", "01 de Marzo de 2026", "N/A", "15 de Diciembre de 2026", "Aprobación de permisos municipales y trazado inicial.")
            ));
        }

        if (resourceRepository.count() == 0) {
            resourceRepository.saveAll(List.of(
                    new Resource("RE001", "Mano de obra", "Maestro de obra de primera", "Jornada", "$45.000", "Activo"),
                    new Resource("RE002", "Mano de obra", "Ayudante de obra", "Jornada", "$25.000", "Activo"),
                    new Resource("RE003", "Materiales", "Cemento 25kg alta resistencia", "Saco", "$6.500", "Activo"),
                    new Resource("RE004", "Materiales", "Hierro 12mm", "Barra", "$4.800", "Activo"),
                    new Resource("RE005", "Equipos", "Retroexcavadora", "Hora", "$45.000", "Activo"),
                    new Resource("RE006", "Equipos", "Camioneta", "Día", "$35.000", "Activo")
            ));
        }
    }
}