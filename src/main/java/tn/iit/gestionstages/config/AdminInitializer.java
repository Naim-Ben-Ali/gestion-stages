package tn.iit.gestionstages.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.enums.Role;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Il n'y a pas d'inscription publique : c'est l'administrateur qui crée les comptes.
 * Au premier démarrage, on crée donc un compte administrateur s'il n'en existe aucun.
 * Identifiants lus dans application.yml / variables d'environnement.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.countByRole(Role.ADMIN) > 0) {
            return;
        }
        Administrateur admin = new Administrateur();
        admin.setNom("Admin");
        admin.setPrenom("Super");
        admin.setEmail(adminEmail);
        admin.setMotDePasse(passwordEncoder.encode(adminPassword));
        admin.setFonction("Responsable des stages");
        utilisateurRepository.save(admin);

        log.warn("Compte administrateur initial créé : {} — changez son mot de passe.", adminEmail);
    }
}
