# Bilan du Sprint 1 — US-01

## Objectif

Réaliser US-01 : authentification des utilisateurs et contrôle des accès selon leurs rôles et les rattachements persistés.

## Travail réalisé

- Mise en place de l’authentification Spring Security, de la gestion des sessions et de la protection CSRF.
- Ajout des comptes de démonstration avec mots de passe encodés et initialisation limitée aux profils `demo` et `test`.
- Contrôles de périmètre étudiant/candidature, tuteur/offre, tuteur/candidature et responsable/offre fondés sur les associations persistées.
- Ajout de tests unitaires, d’intégration JPA et bout en bout pour ces comportements.

## Résultats des tests et couverture

`mvn clean verify` : **21 tests exécutés, 21 réussis, 0 échec, 0 erreur, 0 test ignoré**. Surefire confirme les résultats de chaque suite.

JaCoCo :

- Métier US-01 : lignes **100 % (52/52)**; branches **100 % (46/46)**.
- Projet global : lignes **86,86 %**; branches **69 %**.

## Analyse SonarQube locale

Analyse locale réussie; Quality Gate local **PASSED**. Le rapport JaCoCo a été importé. SonarQube a signalé l’absence de commit `HEAD` et d’informations `blame`. Le Quality Gate du serveur officiel du cours reste à confirmer.

## Écarts et difficultés

La première exécution des tests avait échoué avec 13/15 tests réussis : un refus CSRF et des faux positifs du scan des secrets. Après corrections, les tests ciblés puis la suite complète ont réussi. Lors des nouveaux tests JPA, des identifiants de fixture dépassaient la limite de longueur du modèle; les suffixes ont été raccourcis, puis les tests ciblés et `mvn clean verify` ont réussi.

## Temps consacré

À compléter par le groupe.

## État du sprint

Les tests et l’analyse SonarQube locale sont réussis. Avant la clôture officielle, le groupe doit confirmer le Quality Gate sur le serveur officiel du cours et accepter le présent bilan.
