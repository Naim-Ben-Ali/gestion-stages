package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entreprises")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 100)
    private String secteur;

    @Column(length = 255)
    private String adresse;

    @Email
    @Column(name = "email_contact", length = 150)
    private String emailContact;

    @Column(length = 20)
    private String telephone;

    /** Nom du tuteur côté entreprise. */
    @Column(name = "tuteur_entreprise", length = 150)
    private String tuteurEntreprise;

    /** Pas de cascade : supprimer une entreprise ne doit pas supprimer ses stages (règle dans le service). */
    @OneToMany(mappedBy = "entreprise")
    @ToString.Exclude
    private List<Stage> stages = new ArrayList<>();
}
