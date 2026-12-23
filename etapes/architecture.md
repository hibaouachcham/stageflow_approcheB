# Procédure — Conception de l'architecture

## Objectif

Produire `architecture.md` à partir des exigences et des documents de référence acceptés.

## Sources autorisées

- `AGENTS.md`
- `besoin.md`
- `projet.md` après acceptation.
- `specification.md` après acceptation.
- `donnees.md` après acceptation.

## Travail attendu

Décrire :

1. L'architecture générale de l'application.
2. Les différentes couches.
3. Le rôle et les responsabilités de chaque couche.
4. Les composants et leurs interactions.
5. Les règles de dépendance entre les couches.
6. Les échanges entre les composants.
7. La gestion des erreurs.
8. La sécurité et les mécanismes d'authentification.
9. L'organisation des packages et des modules.
10. Les choix architecturaux et leur justification.

## Règles de dépendance

- Chaque couche doit avoir une responsabilité clairement définie.
- Les dépendances doivent respecter le sens défini dans l'architecture.
- Éviter les dépendances circulaires.
- Séparer les responsabilités métier, techniques et de présentation.
- Ne pas mélanger les accès aux données avec les règles métier.
- Respecter les choix technologiques acceptés dans `projet.md`.
- Ne pas ajouter de couche ou de composant sans justification.

## Cohérence et traçabilité

- Relier les composants aux User Stories concernées.
- Vérifier que les entités de `donnees.md` sont prises en charge par les composants appropriés.
- Vérifier que chaque fonctionnalité dispose d'un chemin architectural cohérent.
- Identifier les responsabilités de chaque composant.
- Justifier les choix architecturaux.
- Signaler les éventuelles contradictions entre les documents.

## Déroulement obligatoire

1. Lire `AGENTS.md` et examiner les documents de référence acceptés.
2. Identifier les composants et leurs responsabilités.
3. Définir les relations et les dépendances.
4. Vérifier la cohérence avec les User Stories et le modèle de données.
5. Signaler les ambiguïtés et contradictions.
6. Proposer un plan d'architecture.
7. Attendre `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
8. Produire uniquement les éléments autorisés.
9. Présenter le résultat et attendre `ACCEPTÉ` ou `À REPRENDRE :`.

## Interdictions

- Ne pas modifier les documents de référence précédents.
- Ne pas introduire de technologie non validée dans `projet.md`.
- Ne pas contredire les règles métier.
- Ne pas commencer le développement pendant cette étape.
- Ne pas prendre de décision architecturale importante sans validation.