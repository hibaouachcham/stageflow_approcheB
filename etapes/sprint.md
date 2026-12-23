# Procédure — Réalisation d'un sprint

## 1. Objectif

Réaliser une seule User Story par sprint, de manière progressive, contrôlée et vérifiable.

## 2. Sources autorisées

- `AGENTS.md`
- `besoin.md`
- `projet.md` après acceptation.
- `specification.md` : uniquement la User Story ciblée et ses dépendances.
- `donnees.md` après acceptation.
- `architecture.md` après acceptation.

## 3. Conditions préalables

Avant de commencer :

1. Vérifier que les documents de référence nécessaires sont acceptés.
2. Vérifier que les dépendances de la User Story sont satisfaites.
3. Vérifier l'état du dépôt avec `git status`.
4. Identifier les critères d'acceptation de la User Story.
5. Vérifier que le sprint respecte la limite de durée définie dans `AGENTS.md`.
6. Vérifier la disponibilité de l'environnement et des outils nécessaires.

Si une condition n'est pas satisfaite, arrêter et demander une clarification.

## 4. Ordre obligatoire du sprint

### Étape 1 — Plan d'implémentation

Présenter :
- L'objectif de la User Story.
- Les critères d'acceptation concernés.
- Les fichiers à créer ou modifier.
- Les composants concernés.
- Les choix techniques.
- Les dépendances.
- Les risques éventuels.
- Les dépendances supplémentaires éventuelles.

Attendre `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.

### Étape 2 — Plan de tests

Proposer les tests :
- Tests unitaires.
- Tests d'intégration.
- Tests bout en bout.

Chaque test doit être relié à un critère d'acceptation précis.

Préciser les données de test, les résultats attendus et les conditions d'exécution.

Attendre la validation du plan de tests.

### Étape 3 — Écriture des tests

Écrire uniquement les tests autorisés par le plan validé.

Exécuter les tests avant l'implémentation lorsque cela est techniquement possible, afin d'identifier l'état initial.

Présenter les tests créés et les résultats initiaux.

Attendre leur acceptation.

Ne jamais modifier un test existant pour faire passer artificiellement une fonctionnalité.

### Étape 4 — Implémentation

Développer uniquement le code nécessaire à la User Story.

Respecter :
- `architecture.md`.
- Les conventions de `projet.md`.
- Les critères d'acceptation.
- Les règles de sécurité.
- Le plan d'implémentation validé.

Ne pas ajouter de fonctionnalité supplémentaire.

Présenter les modifications et attendre leur acceptation.

### Étape 5 — Exécution des tests

Exécuter les tests prévus après l'implémentation.

Présenter :
- Les commandes exécutées.
- Le nombre de tests réussis et échoués.
- Les erreurs éventuelles.
- Les critères d'acceptation vérifiés.
- Les différences avec les résultats initiaux.

Si un test échoue :
- Analyser la cause.
- Ne pas modifier le test pour masquer le défaut.
- Proposer un plan de correction.
- Attendre sa validation avant toute modification.

Attendre l'acceptation des résultats.

### Étape 6 — Analyse SonarQube

Effectuer l'analyse de qualité du code avec SonarQube.

Présenter les résultats disponibles :
- Bugs.
- Vulnérabilités.
- Code smells.
- Couverture des tests, si disponible.
- Éventuels problèmes de qualité.

Ne pas inventer de résultats si SonarQube n'est pas disponible.

Signaler les problèmes bloquants et proposer les corrections nécessaires.

Attendre l'acceptation.

### Étape 7 — Bilan du sprint

Présenter :
- La User Story réalisée.
- Les critères d'acceptation satisfaits et non satisfaits.
- Les fichiers créés ou modifiés.
- Les résultats initiaux et finaux des tests.
- Les résultats SonarQube.
- Les difficultés rencontrées.
- Les éléments restant à traiter.
- La durée réellement consacrée au sprint.

Enregistrer les traces dans `sprints/US-xx/`.

Attendre `ACCEPTÉ` avant de passer à la User Story suivante.

## 5. Règles impératives

- Un sprint = une seule User Story.
- Ne pas développer plusieurs User Stories dans le même sprint.
- Ne pas commencer une étape sans validation de la précédente.
- Ne pas modifier les tests existants pour masquer un défaut.
- Ne pas ajouter de dépendance sans l'avoir annoncée dans le plan validé.
- Ne pas dépasser la durée maximale définie dans `AGENTS.md`.
- Ne jamais inventer des résultats de tests ou d'analyse.
- Ne jamais passer au sprint suivant sans acceptation du bilan.