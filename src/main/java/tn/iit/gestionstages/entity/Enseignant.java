package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.Role;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("ENSEIGNANT")
@Getter
@Setter
@ToString(callSuper = true)
public class Enseignant extends Utilisateur {

    @Column(length = 60)
    private String grade; // ex. "Maître assistant"

    @Column(length = 100)
    private String departement;

    /** Côté inverse : la clé étrangère est dans stages.encadrant_id. */
    @OneToMany(mappedBy = "encadrant")
    @ToString.Exclude
    private List<Stage> stagesEncadres = new ArrayList<>();

    public Enseignant() {
        super(Role.ENSEIGNANT);
    }
}
