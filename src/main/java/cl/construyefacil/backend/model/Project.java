package cl.construyefacil.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {

    @Id
    private String id; // Ej: "PR001", "PR002"

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String client;

    private String type;
    private String budget;
    private Integer progress;
    private String status;
    private String startDate;
    private String lastInspection;
    private String estimatedDelivery;

    @Column(length = 1000)
    private String summary;
}