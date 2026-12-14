package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "mascotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "mascotas", itemRelation = "mascota")
@Schema(description = "Mascota registrada en la clínica veterinaria")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la mascota", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre de la mascota", example = "Firulais")
    private String nombre;

    @Schema(description = "Especie de la mascota", example = "Perro")
    private String especie;

    @Schema(description = "Raza de la mascota", example = "Mestizo")
    private String raza;

    @Schema(description = "Fecha de nacimiento (ISO-8601)", example = "2020-01-01")
    private LocalDate fechaNacimiento;

    @Schema(description = "Sexo de la mascota", example = "M")
    private String sexo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Propietario de la mascota", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario propietario;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @JsonIgnore
    @Schema(description = "Citas de la mascota", accessMode = Schema.AccessMode.READ_ONLY)
    private List<Cita> citas;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @JsonIgnore
    @Schema(description = "Expedientes médicos de la mascota", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ExpedienteMedico> expedientesMedicos;
}
