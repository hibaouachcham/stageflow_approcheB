# Procédure — Modélisation des données

## Objectif

Produire `donnees.md` en cohérence avec les exigences du client et les décisions validées dans les documents précédents.

## Sources autorisées

- `AGENTS.md`
- `besoin.md`
- `projet.md` après acceptation.
- `specification.md` après acceptation.

## Travail attendu

Décrire :

1. Les entités métier.
2. Les attributs de chaque entité.
3. Les types de données.
4. Les identifiants et contraintes.
5. Les relations entre entités.
6. Les cardinalités.
7. Les règles d'intégrité.
8. Les cycles de vie et les différents états.
9. Les règles de validation des données.

## Présentation attendue

Pour chaque entité, préciser :

- Nom.
- Description.
- Attributs et types.
- Clé primaire.
- Clés étrangères éventuelles.
- Relations et cardinalités.
- Attributs obligatoires et facultatifs.
- Contraintes métier.
- Règles de validation.

Inclure un diagramme conceptuel ou une représentation textuelle des relations lorsque cela est pertinent.

## Cohérence et traçabilité

- Relier les entités aux User Stories concernées.
- Vérifier que chaque donnée nécessaire aux fonctionnalités est représentée.
- Vérifier la cohérence des relations et des cardinalités.
- Distinguer les règles métier des choix techniques de stockage.
- Signaler les informations manquantes ou contradictoires.
- Ne pas choisir un système de stockage ou une technologie non validés.

## Déroulement obligatoire

1. Lire `AGENTS.md` et examiner les documents de référence acceptés.
2. Identifier les entités, attributs, relations et contraintes.
3. Vérifier la cohérence avec les User Stories.
4. Signaler les informations manquantes et contradictions.
5. Proposer un plan de modélisation.
6. Attendre `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
7. Produire uniquement les éléments autorisés.
8. Présenter le résultat et les éventuels points à clarifier.
9. Attendre `ACCEPTÉ` ou `À REPRENDRE :`.

## Interdictions

- Ne pas inventer d'entités ou de règles métier.
- Ne pas modifier les documents de référence précédents.
- Ne pas commencer l'implémentation.
- Ne pas ignorer les contraintes d'intégrité.
- Ne pas prendre de décision technique sans validation.