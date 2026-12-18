package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.StatutStage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité centrale : relie un étudiant, une entreprise d'accueil et un enseignant encadrant.
 * Elle "possède" ses étapes, réunions, observations et livrables (cascade + orphanRemoval).
 */
@Entity
@Table(name = "stages")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String sujet;

    @Column(length = 2000)
    private String description;

    @NotNull
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutStage statut = StatutStage.AFFECTE;

    // ---------- Relations ManyToOne (côté propriétaire : clés étrangères ici) ----------

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    @ToString.Exclude
    private Etudiant etudiant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    @ToString.Exclude
    private Entreprise entreprise;

    /** Nullable : l'administrateur affecte l'encadrant après la création du stage. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    @ToString.Exclude
    private Enseignant encadrant;

    // ---------- Relations OneToMany (composition : le stage possède ses enfants) ----------

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    @ToString.Exclude
    private List<EtapeStage> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateReunion DESC")
    @ToString.Exclude
    private List<ReunionSuivi> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateCreation DESC")
    @ToString.Exclude
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDepot DESC")
    @ToString.Exclude
    private List<Livrable> livrables = new ArrayList<>();

    // ---------- Méthodes utilitaires : gardent les deux côtés de la relation synchronisés ----------

    public void ajouterEtape(EtapeStage etape) {
        etapes.add(etape);
        etape.setStage(this);
    }

    public void retirerEtape(EtapeStage etape) {
        etapes.remove(etape);
        etape.setStage(null);
    }

    public void ajouterReunion(ReunionSuivi reunion) {
        reunions.add(reunion);
        reunion.setStage(this);
    }

    public void ajouterObservation(Observation observation) {
        observations.add(observation);
        observation.setStage(this);
    }

    public void ajouterLivrable(Livrable livrable) {
        livrables.add(livrable);
        livrable.setStage(this);
    }

    /** Avancement global = moyenne des avancements des étapes (0 si aucune étape). */
    public int getAvancementGlobal() {
        if (etapes.isEmpty()) {
            return 0;
        }
        return (int) Math.round(etapes.stream()
                .mapToInt(e -> e.getAvancement() == null ? 0 : e.getAvancement())
                .average()
                .orElse(0));
    }
}
