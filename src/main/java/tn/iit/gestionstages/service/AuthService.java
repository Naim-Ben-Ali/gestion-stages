package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.auth.ChangePasswordRequest;
import tn.iit.gestionstages.dto.auth.LoginRequest;
import tn.iit.gestionstages.dto.auth.LoginResponse;
import tn.iit.gestionstages.dto.auth.UtilisateurInfo;

public interface AuthService {

    /** Vérifie email + mot de passe et renvoie un token JWT (API REST / CSR). */
    LoginResponse login(LoginRequest request);

    /** Informations de l'utilisateur connecté. */
    UtilisateurInfo getUtilisateurConnecte();

    /** Changement de mot de passe par l'utilisateur connecté (vérifie l'ancien). */
    void changerMotDePasse(ChangePasswordRequest request);

    /** Hache un mot de passe en clair : à utiliser dans les services qui créent des comptes. */
    String encoderMotDePasse(String motDePasseEnClair);
}
