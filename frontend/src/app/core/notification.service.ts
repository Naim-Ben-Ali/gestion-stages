import { Injectable, signal } from '@angular/core';

export interface Message {
  type: 'succes' | 'erreur';
  texte: string;
}

/** Message affiché en bas de l'écran pendant quelques secondes. */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly message = signal<Message | null>(null);
  private minuteur?: ReturnType<typeof setTimeout>;

  succes(texte: string): void {
    this.afficher({ type: 'succes', texte });
  }

  erreur(texte: string): void {
    this.afficher({ type: 'erreur', texte });
  }

  private afficher(message: Message): void {
    clearTimeout(this.minuteur);
    this.message.set(message);
    this.minuteur = setTimeout(() => this.message.set(null), 5000);
  }
}
