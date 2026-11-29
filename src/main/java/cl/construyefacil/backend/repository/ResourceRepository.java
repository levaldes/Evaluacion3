package cl.construyefacil.backend.repository;

import cl.construyefacil.backend.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, String> {
}