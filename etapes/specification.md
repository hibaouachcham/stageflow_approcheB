# Procédure — Élaboration de la spécification

## Objectif

Produire `specification.md` à partir des exigences de `besoin.md` et des décisions acceptées dans `projet.md`.

## Sources autorisées

- `AGENTS.md`
- `besoin.md`
- `projet.md` après acceptation.

## Travail attendu

Pour chaque fonctionnalité identifiée, définir une User Story au format :

En tant que [acteur], je veux [fonctionnalité] afin de [objectif].

Chaque User Story doit contenir :

1. Un identifiant unique et séquentiel : `US-01`, `US-02`, etc.
2. Un titre explicite.
3. L'acteur concerné.
4. La description de la User Story.
5. Les critères d'acceptation vérifiables.
6. Les règles métier associées.
7. Les dépendances fonctionnelles et techniques éventuelles.
8. Les tests nécessaires : unitaires, intégration et bout en bout.

## Qualité des critères d'acceptation

- Ils doivent être précis, observables et testables.
- Ils doivent couvrir les cas normaux, les cas limites et les cas d'erreur pertinents.
- Ils ne doivent introduire aucune nouvelle exigence.
- Chaque critère doit posséder un identifiant unique et être relié aux tests correspondants.
- Les tests doivent permettre de vérifier objectivement le respect du critère.

## Couverture et cohérence

- Vérifier que chaque exigence fonctionnelle du besoin est couverte.
- Signaler les exigences non couvertes ou ambiguës.
- Éviter les doublons entre User Stories.
- Une User Story doit représenter une fonctionnalité cohérente et suffisamment indépendante.
- Ne pas découper artificiellement une fonctionnalité.
- Ne pas regrouper plusieurs fonctionnalités indépendantes sans justification.

## Déroulement obligatoire

1. Lire `AGENTS.md`, `besoin.md` et le `projet.md` accepté.
2. Identifier les acteurs et les fonctionnalités.
3. Détecter les ambiguïtés, contradictions et dépendances.
4. Vérifier la couverture des exigences.
5. Proposer un plan de spécification.
6. Attendre `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
7. Produire uniquement les User Stories autorisées.
8. Présenter les résultats et les éventuelles ambiguïtés.
9. Attendre `ACCEPTÉ` ou `À REPRENDRE :`.

## Interdictions

- Ne jamais modifier `besoin.md`.
- Ne pas inventer de fonctionnalités ou de règles métier.
- Ne pas commencer l'implémentation.
- Ne pas considérer une proposition comme une décision acceptée.
- Ne pas poursuivre sans validation explicite.