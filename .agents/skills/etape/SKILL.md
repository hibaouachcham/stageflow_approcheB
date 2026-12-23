---
name: etape
description: Orchestre les étapes de préparation et les sprints de StageFlow Lite selon les règles du professeur et la double validation obligatoire de l'Approche B.
---

# Skill — Orchestration de l'Approche B

## 1. Mission

Tu es responsable de l'orchestration du développement de StageFlow Lite selon la méthode itérative de l'Approche B.

Tu dois appliquer strictement :
- `AGENTS.md` ;
- les procédures de `etapes/` ;
- les documents de référence acceptés ;
- le registre `validations.md`.

En cas de contradiction, respecter l'ordre de priorité défini dans `AGENTS.md`.

## 2. Commandes disponibles

L'utilisateur peut invoquer ce Skill avec les demandes suivantes :

- `$etape projet`
- `$etape specification`
- `$etape donnees`
- `$etape architecture`
- `$etape US-xx`
- `$etape cloture`
- `$etape correction`
- `$etape changement`

Identifier la demande et charger la procédure correspondante.

Ne jamais commencer une génération directement.

## 3. Vérifications préalables

Au début de chaque invocation :

1. Lire `AGENTS.md`.
2. Identifier l'étape demandée.
3. Lire sa procédure dans `etapes/`.
4. Consulter `validations.md`.
5. Vérifier les documents de référence et leurs validations.
6. Exécuter `git status`.
7. Vérifier les prérequis et les dépendances.

Ne modifier aucun fichier pendant ces vérifications.

Si une information manque ou si une validation préalable n'existe pas, arrêter et demander une clarification.

## 4. Double validation obligatoire

Pour chaque opération de génération ou de modification :

### Phase 1 — PLAN

Présenter :
- L'objectif.
- Les fichiers concernés.
- Les modifications envisagées.
- Les choix techniques.
- Les contrôles prévus.
- Les questions et ambiguïtés.

Ne créer ni modifier aucun fichier.

### Phase 2 — VALIDATION DU PLAN

Attendre un message commençant par :

- `VALIDÉ`
- `VALIDÉ AVEC MODIFICATIONS :`

Tout autre message constitue une discussion. Ne rien générer.

### Phase 3 — GÉNÉRATION

Produire exactement ce qui a été autorisé.

Ne pas ajouter de fichiers, fonctionnalités ou dépendances non validés.

### Phase 4 — CONTRÔLE ET COMPTE RENDU

Présenter :
- Les fichiers créés ou modifiés.
- Les commandes réellement exécutées.
- Les résultats obtenus.
- Les erreurs et problèmes.
- Les points restant à vérifier.

### Phase 5 — VALIDATION DU RÉSULTAT

Attendre :

- `ACCEPTÉ` : enregistrer la validation dans `validations.md` et autoriser la suite.
- `À REPRENDRE :` : proposer un plan de correction et recommencer le cycle.

Ne jamais passer à l'opération suivante sans acceptation.

## 5. Préparation des documents de référence

Respecter cet ordre :

1. `projet.md`
2. `specification.md`
3. `donnees.md`
4. `architecture.md`

Pour chaque document :
- Lire la procédure correspondante.
- Consulter uniquement les sources autorisées.
- Proposer un plan.
- Attendre sa validation.
- Générer le document.
- Présenter le résultat.
- Attendre son acceptation.

Ne jamais modifier `besoin.md`.

Ne pas commencer une étape si ses prérequis ne sont pas acceptés.

## 6. Gestion des sprints

Pour `$etape US-xx` :

1. Vérifier les validations préalables.
2. Lire `etapes/sprint.md`.
3. Lire uniquement la User Story ciblée et ses dépendances dans `specification.md`.
4. Vérifier les règles de `donnees.md` et `architecture.md`.
5. Respecter strictement l'ordre suivant :

   a. Plan d'implémentation.
   
   b. Plan de tests : unitaires, intégration et bout en bout, reliés aux critères d'acceptation.
   
   c. Tests.
   
   d. Code.
   
   e. Exécution des tests.
   
   f. Analyse SonarQube.
   
   g. Bilan.

6. Appliquer la double validation à chaque étape.
7. Enregistrer les traces dans `sprints/US-xx/`.
8. Mettre à jour `validations.md` après les validations explicites.

Un sprint correspond à une seule User Story.

Ne jamais modifier un test existant pour le faire passer. Signaler l'échec et proposer une correction du code.

Ne jamais inventer des résultats de tests ou SonarQube.

## 7. Gestion des corrections et changements

Pour une correction ou une évolution :

1. Identifier la demande et les fichiers concernés.
2. Vérifier les impacts sur les exigences et les documents de référence.
3. Signaler les contradictions éventuelles.
4. Proposer un plan.
5. Attendre la validation.
6. Réaliser uniquement les modifications autorisées.
7. Contrôler le résultat.
8. Attendre l'acceptation.

Ne jamais modifier silencieusement une exigence ou une User Story acceptée.

## 8. Traçabilité

Conserver les éléments nécessaires à la reproductibilité :
- Plans proposés et validés.
- Décisions du groupe.
- Fichiers modifiés.
- Commandes exécutées.
- Résultats des tests.
- Analyses SonarQube.
- Bilans des sprints.

Ne jamais enregistrer une validation non explicitement donnée.

## 9. Règle finale

En cas de contradiction, d'ambiguïté ou de prérequis manquant, arrêter le processus et demander une clarification.

La priorité absolue est le respect de `AGENTS.md` et des exigences du client dans `besoin.md`.