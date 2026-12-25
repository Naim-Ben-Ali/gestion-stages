/** Petits utilitaires de dates partagés par les tableaux de bord. */

/** « Bonjour » le jour, « Bonsoir » à partir de 18 h. */
export function salutation(maintenant = new Date()): string {
  return maintenant.getHours() >= 18 ? 'Bonsoir' : 'Bonjour';
}

/** Nombre de jours entre aujourd'hui et une date ISO (négatif si elle est passée). */
export function joursRestants(dateIso: string, maintenant = new Date()): number {
  const cible = new Date(dateIso.slice(0, 10) + 'T00:00:00');
  const auj = new Date(maintenant.getFullYear(), maintenant.getMonth(), maintenant.getDate());
  return Math.round((cible.getTime() - auj.getTime()) / 86_400_000);
}
