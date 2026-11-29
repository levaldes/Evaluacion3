package cl.construyefacil.backend.repository;

import cl.construyefacil.backend.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {
    List<Project> findByClientIgnoreCase(String client);
}