package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

/**
 * Livrable déposé par l'étudiant sous forme de lien (GitHub, Google Drive…), pas de fichier binaire.
 */
@Entity
@Table(name = "livrables")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String titre;

    @NotBlank
    @URL
    @Column(nullable = false, length = 500)
    private String lien;

    @Column(length = 1000)
    private String description;

    @CreationTimestamp
    @Column(name = "date_depot", updatable = false)
    private LocalDateTime dateDepot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    @ToString.Exclude
    private Stage stage;

    /** Optionnel : livrable rattaché à une étape précise. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_id")
    @ToString.Exclude
    private EtapeStage etape;
}
