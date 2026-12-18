package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.ModeReunion;

import java.time.LocalDateTime;

@Entity
@Table(name = "reunions_suivi")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class ReunionSuivi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "date_reunion", nullable = false)
    private LocalDateTime dateReunion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModeReunion mode;

    /** Salle (présentiel) ou lien de visioconférence (en ligne). */
    @Column(length = 255)
    private String lieu;

    @Column(name = "ordre_du_jour", length = 1000)
    private String ordreDuJour;

    @Column(name = "compte_rendu", length = 2000)
    private String compteRendu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    @ToString.Exclude
    private Stage stage;
}
