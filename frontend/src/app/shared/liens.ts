import { Pipe, PipeTransform } from '@angular/core';

/** Vrai si le texte est une adresse web (le "lieu" d'une réunion en ligne, par exemple). */
@Pipe({ name: 'estLien' })
export class EstLien implements PipeTransform {
  transform(texte: string | null): boolean {
    return /^https?:\/\/\S+$/i.test(texte ?? '');
  }
}
