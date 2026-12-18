package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.StatutEtape;

import java.time.LocalDate;

/**
 * Étape de progression du stage.
 * Cycle : A_FAIRE → (étudiant déclare) DECLAREE → (encadrant) VALIDEE ou REJETEE.
 */
@Entity
@Table(name = "etapes_stage")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class EtapeStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String titre; // ex. "Analyse des besoins"

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer ordre;

    @Column(length = 1000)
    private String description;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private Integer avancement = 0;

    @Column(name = "commentaire_etudiant", length = 1000)
    private String commentaireEtudiant;

    /** Motif saisi par l'encadrant en cas de rejet. */
    @Column(name = "commentaire_encadrant", length = 1000)
    private String commentaireEncadrant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    @ToString.Exclude
    private Stage stage;
}
