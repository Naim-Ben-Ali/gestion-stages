package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import tn.iit.gestionstages.enums.TypeObservation;

import java.time.LocalDateTime;

@Entity
@Table(name = "observations")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 2000)
    private String contenu;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeObservation type;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    @ToString.Exclude
    private Stage stage;

    /** Relation unidirectionnelle : l'enseignant n'a pas besoin de la liste de ses observations. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    @ToString.Exclude
    private Enseignant auteur;

    /** Optionnelle : observation formulée pendant une réunion précise. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reunion_id")
    @ToString.Exclude
    private ReunionSuivi reunion;
}
