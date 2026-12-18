package tn.iit.gestionstages.controller.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.auth.ChangePasswordRequest;
import tn.iit.gestionstages.dto.auth.LoginRequest;
import tn.iit.gestionstages.dto.auth.LoginResponse;
import tn.iit.gestionstages.dto.auth.UtilisateurInfo;
import tn.iit.gestionstages.service.AuthService;

/**
 * Endpoints d'authentification pour l'interface CSR.
 *   POST /api/auth/login         → public, renvoie le token JWT
 *   GET  /api/auth/me            → utilisateur connecté
 *   PUT  /api/auth/mot-de-passe  → changement de mot de passe
 *
 * (L'interface SSR utilise le formulaire /login géré directement par Spring Security.)
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UtilisateurInfo me() {
        return authService.getUtilisateurConnecte();
    }

    @PutMapping("/mot-de-passe")
    public ResponseEntity<Void> changerMotDePasse(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changerMotDePasse(request);
        return ResponseEntity.noContent().build();
    }

    /** Échec de connexion → 401 avec un message générique (on ne dit pas si c'est l'email ou le mot de passe). */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthError(AuthenticationException ex) {
        String message = (ex instanceof DisabledException)
                ? "Ce compte est désactivé"
                : "Email ou mot de passe incorrect";
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, message);
        problem.setTitle("Authentification échouée");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }
}
