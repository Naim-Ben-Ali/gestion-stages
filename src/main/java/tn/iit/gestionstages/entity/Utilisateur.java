package tn.iit.gestionstages.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.Role;

@Entity
@Table(name = "utilisateur")
@Inheritance(strategy= InheritanceType.SINGLE_TABLE)
@Getter
@Setter
@ToString
public abstract  class Utilisateur {
 @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String nom;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String prenom;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 20)
    private String telephone;

    /** Toujours stocké haché (BCrypt), jamais en clair. */
    @NotBlank
    @ToString.Exclude
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    /** Fixé par le constructeur de chaque sous-classe. */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Permet à l'administrateur de désactiver un compte sans le supprimer. */
    @Column(nullable = false)
    private boolean actif = true;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    protected Utilisateur() {
        // requis par JPA
    }

    protected Utilisateur(Role role) {
        this.role = role;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
