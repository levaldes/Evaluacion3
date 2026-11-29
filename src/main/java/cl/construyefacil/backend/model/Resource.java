package cl.construyefacil.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "resources")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Resource {

    @Id
    private String id; // Ej: "RE001", "RE002"

    private String type;
    private String description;
    private String unit;
    private String cost;
    private String status;
}