package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tn.iit.gestionstages.enums.Role;

@Entity
@DiscriminatorValue("ADMIN")
@Getter
@Setter
@ToString(callSuper = true)
public class Administrateur extends Utilisateur {

    @Column(length = 100)
    private String fonction; // ex. "Responsable des stages"

    public Administrateur() {
        super(Role.ADMIN);
    }
}
