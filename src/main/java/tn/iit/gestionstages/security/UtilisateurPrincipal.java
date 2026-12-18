package tn.iit.gestionstages.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.enums.Role;

import java.util.Collection;
import java.util.List;

/**
 * Adaptateur entre notre entité Utilisateur et l'interface UserDetails de Spring Security.
 * On ne stocke que des valeurs simples (pas l'entité) pour éviter les problèmes de LazyInitialization
 * quand l'objet vit dans la session HTTP.
 */
public class UtilisateurPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String motDePasse;
    private final String nomComplet;
    private final Role role;
    private final boolean actif;

    public UtilisateurPrincipal(Utilisateur u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.motDePasse = u.getMotDePasse();
        this.nomComplet = u.getNomComplet();
        this.role = u.getRole();
        this.actif = u.isActif();
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return motDePasse;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return actif;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
