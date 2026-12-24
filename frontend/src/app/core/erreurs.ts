import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, FormGroup } from '@angular/forms';

import { ProblemeApi } from './models';

/** Transforme une erreur HTTP en phrase lisible. */
export function messageErreur(erreur: unknown): string {
  if (!(erreur instanceof HttpErrorResponse)) {
    return 'Une erreur inattendue est survenue.';
  }
  const detail = (erreur.error as ProblemeApi | null)?.detail;
  if (detail) {
    return detail;
  }
  switch (erreur.status) {
    case 0:
    case 502:
    case 503:
    case 504:
      return 'Le serveur est injoignable. Vérifiez que Spring Boot est démarré.';
    case 401:
      return 'Votre session a expiré, reconnectez-vous.';
    case 403:
      return "Vous n'avez pas accès à cette ressource.";
    case 404:
      return 'Ressource introuvable.';
    default:
      return `Erreur du serveur (${erreur.status}).`;
  }
}

/** Reporte les erreurs @Valid du serveur sous les champs du formulaire, et renvoie le message général. */
export function reporterErreurs(formulaire: FormGroup, erreur: unknown): string {
  if (erreur instanceof HttpErrorResponse) {
    const erreurs = (erreur.error as ProblemeApi | null)?.erreurs ?? {};
    for (const [champ, message] of Object.entries(erreurs)) {
      formulaire.get(champ)?.setErrors({ serveur: message });
    }
    formulaire.markAllAsTouched();
  }
  return messageErreur(erreur);
}

/** Message à afficher sous un champ, ou null si le champ est valide ou pas encore visité. */
export function erreurChamp(controle: AbstractControl): string | null {
  const e = controle.errors;
  if (!e || !controle.touched) {
    return null;
  }
  if (e['serveur']) return e['serveur'];
  if (e['required']) return 'Ce champ est obligatoire';
  if (e['email']) return "L'email n'est pas valide";
  if (e['minlength']) return `${e['minlength'].requiredLength} caractères minimum`;
  if (e['maxlength']) return `${e['maxlength'].requiredLength} caractères maximum`;
  if (e['min']) return `La valeur minimale est ${e['min'].min}`;
  if (e['max']) return `La valeur maximale est ${e['max'].max}`;
  if (e['pattern']) return 'Le lien doit commencer par http:// ou https://';
  return 'Valeur invalide';
}
