package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.dto.auth.ChangePasswordRequest;
import tn.iit.gestionstages.dto.auth.LoginRequest;
import tn.iit.gestionstages.dto.auth.LoginResponse;
import tn.iit.gestionstages.dto.auth.UtilisateurInfo;
import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.security.JwtService;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.security.UtilisateurPrincipal;
import tn.iit.gestionstages.service.AuthService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // Lève BadCredentialsException (mauvais identifiants) ou DisabledException (compte désactivé)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse()));

        UtilisateurPrincipal principal = (UtilisateurPrincipal) authentication.getPrincipal();
        String token = jwtService.genererToken(principal);

        Utilisateur utilisateur = trouverParId(principal.getId());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(),
                UtilisateurInfo.from(utilisateur));
    }

    @Override
    @Transactional(readOnly = true)
    public UtilisateurInfo getUtilisateurConnecte() {
        return UtilisateurInfo.from(trouverParId(SecurityUtils.getCurrentUserId()));
    }

    @Override
    @Transactional
    public void changerMotDePasse(ChangePasswordRequest request) {
        Utilisateur utilisateur = trouverParId(SecurityUtils.getCurrentUserId());

        if (!passwordEncoder.matches(request.ancienMotDePasse(), utilisateur.getMotDePasse())) {
            throw new BusinessRuleException("L'ancien mot de passe est incorrect");
        }
        if (passwordEncoder.matches(request.nouveauMotDePasse(), utilisateur.getMotDePasse())) {
            throw new BusinessRuleException("Le nouveau mot de passe doit être différent de l'ancien");
        }
        utilisateur.setMotDePasse(passwordEncoder.encode(request.nouveauMotDePasse()));
        // pas de save() : l'entité est managée, Hibernate fait l'UPDATE au commit (dirty checking)
    }

    @Override
    public String encoderMotDePasse(String motDePasseEnClair) {
        return passwordEncoder.encode(motDePasseEnClair);
    }

    private Utilisateur trouverParId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }
}
