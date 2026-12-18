package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.Role;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("ETUDIANT")
@Getter
@Setter
@ToString(callSuper = true)
public class Etudiant extends Utilisateur {

    @NotBlank
    // SINGLE_TABLE : colonne partagée, NULL pour les admins et enseignants (obligatoire via @NotBlank)
    @Column(unique = true, length = 20)
    private String matricule;

    @Column(length = 100)
    private String filiere;

    @Column(length = 30)
    private String niveau; // ex. "4ème année"

    /** Un étudiant peut avoir plusieurs stages au fil des années (un seul actif : règle dans le service). */
    @OneToMany(mappedBy = "etudiant")
    @ToString.Exclude
    private List<Stage> stages = new ArrayList<>();

    public Etudiant() {
        super(Role.ETUDIANT);
    }
}
