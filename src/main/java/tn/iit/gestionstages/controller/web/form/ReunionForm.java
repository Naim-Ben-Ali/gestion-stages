package tn.iit.gestionstages.controller.web.form;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.iit.gestionstages.enums.ModeReunion;

/** Formulaire SSR : l'encadrant planifie ou modifie une réunion de suivi. */
@Getter
@Setter
@NoArgsConstructor
public class ReunionForm {

    @NotNull(message = "La date et l'heure sont obligatoires")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateReunion;

    @NotNull(message = "Le mode de la réunion est obligatoire")
    private ModeReunion mode;

    @Size(max = 255, message = "Le lieu ne doit pas dépasser 255 caractères")
    private String lieu;

    @Size(max = 1000, message = "L'ordre du jour ne doit pas dépasser 1000 caractères")
    private String ordreDuJour;
}
