# Registre des validations — StageFlow Lite (Approche B)

Ce fichier conserve les décisions et validations du groupe pendant la préparation et le développement.

Aucune étape ne peut être considérée comme terminée sans validation explicite.

## 1. Règles

- `VALIDÉ` : le plan est autorisé.
- `VALIDÉ AVEC MODIFICATIONS :` : le plan est autorisé avec les modifications précisées.
- `ACCEPTÉ` : le résultat est accepté.
- `À REPRENDRE :` : le résultat nécessite une correction.

Chaque validation doit être associée à une étape précise ou à une User Story.

Une validation ne vaut jamais automatiquement pour les étapes suivantes.

## 2. Préparation des documents de référence

| Document | Plan validé | Résultat accepté | Statut |
|---|---|---|---|
| projet.md | Oui | Oui | Accepté |
| specification.md | Oui | Oui | Accepté |
| donnees.md | Oui | Oui | Accepté |
| architecture.md | Oui | Oui | Accepté |

## 3. Suivi détaillé des sprints

| Sprint | User Story | Étape actuelle | Plan validé | Résultat accepté | Statut |
|---|---|---|---|---|---|
| Sprint 1 | US-01 | Tests exécutés et acceptés; prêt pour préparation du plan SonarQube | Oui | Oui | Prêt pour l’étape SonarQube |
| Sprint 2 | US-02 | Implémentation, tests, analyse SonarQube, bilan et journal IA acceptés | Oui | Oui | Bornes métier de durée et de nombre de postes, et correspondance avec le Quality Gate officiel du cours restent à confirmer |
| Sprint 3 | US-03 | Clôture documentaire acceptée; prête pour préparation Git | Oui | Oui | Quality Gate non confirmé indépendamment; H2 manuelle non consultée; anomalie du lien Modifier conservée |

Chaque sprint doit également conserver ses traces dans `sprints/US-xx/`.

### Commandes de compilation exécutées — US-01

- `mvn -DskipTests compile` — `BUILD SUCCESS`; 20 classes de production compilées. La première tentative a échoué avant compilation, car le sandbox ne résolvait pas Maven Central; la même commande a ensuite réussi avec l’accès réseau autorisé.
- `mvn -DskipTests test-compile` — `BUILD SUCCESS`; 6 fichiers de test compilés. L’option `-DskipTests` a empêché l’exécution des tests.

### Exécution des tests US-01

- Exécution ciblée : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" "-Dtest=AccessFlowEndToEndTest#invalidCredentialsAndMissingCsrfAreRejected,RepositorySecretScanTest" test` — `BUILD SUCCESS`; 3 tests exécutés, 3 réussis, 0 échec, 0 erreur, 0 ignoré.
- Exécution complète : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" test` — `BUILD SUCCESS`; 15 tests exécutés, 15 réussis, 0 échec, 0 erreur, 0 ignoré.
- Confirmation Surefire : les rapports `target/surefire-reports/TEST-*.xml` confirment `AccessScopeServiceTest` 4/4, `AccessFlowEndToEndTest` 4/4, `AccessScopeIntegrationTest` 5/5 et `RepositorySecretScanTest` 2/2. Aucun test n’est ignoré.
- Traçabilité finale : US01-CA01 — `validLoginUsesCsrfRedirectAndSessionCookie` et `invalidCredentialsAndMissingCsrfAreRejected`; US01-CA02 — `demonstrationAccountsCoverRolesProgramsAndCompaniesWithoutPlaintextPasswords` et les connexions des rôles dans `AccessFlowEndToEndTest`; US01-CA03 — les 4 tests unitaires, les 5 tests d’intégration de périmètre et `anonymousAndOutOfScopeRequestsAreRefusedWithoutResourceDisclosure`; US01-CA04 — le test d’intégration des comptes encodés et les 2 tests de `RepositorySecretScanTest`. Tous ces tests ont réussi.
- L’exécution initiale de `mvn test` avait donné `BUILD FAILURE`, avec 13/15 réussis et 2 échecs. Cet échec est conservé dans l’historique ci-dessous comme résultat initial; il a été suivi des corrections acceptées, des tests ciblés réussis et du résultat final complet 15/15. Les rapports détaillés Surefire sont sous `target/surefire-reports`.

## 4. Historique des validations

| Date | Étape / Sprint | Type de validation | Décision | Commentaire | Preuve |
|---|---|---|---|---|---|
| 2026-12-21 | Préparation projet.md | Plan | VALIDÉ | Rédaction de projet.md selon le besoin client et les choix exprimés par le groupe | Échange du 2026-12-21 |
| 2026-12-21 | Préparation projet.md | Résultat | À REPRENDRE | Correction demandée pour la section 3, Modèle d’IA utilisé | Échange du 2026-12-21 |
| 2026-12-21 | Correction projet.md, section 3 | Plan | VALIDÉ | Confirmer que le modèle et l’effort réels restent à préciser et ajouter les paramètres de référence de l’Approche A | Échange du 2026-12-21 |
| 2026-12-21 | Préparation projet.md après correction | Résultat | ACCEPTÉ | Section 3 corrigée ; résultat accepté par le groupe | Échange du 2026-12-21 |
| 2026-12-22 | Préparation specification.md | Plan | VALIDÉ | Rédiger les User Stories, critères d’acceptation, tests associés et couverture des exigences; consigner la clarification du groupe concernant le retour au brouillon après refus | Échange du 2026-12-22 |
| 2026-12-22 | Préparation specification.md | Résultat | À REPRENDRE | Ajout demandé de la traçabilité RG-02 pour les transitions de statut des offres | Échange du 2026-12-22 |
| 2026-12-22 | Correction specification.md — traçabilité RG-02 | Plan | VALIDÉ | Ajouter les critères et tests d’historisation dans US-02 et US-03, puis mettre à jour la couverture RG-02 | Échange du 2026-12-22 |
| 2026-12-22 | Acceptation specification.md après correction | Résultat | ACCEPTÉ | Correction de RG-02 acceptée; les ambiguïtés documentées sont conservées pour les étapes ultérieures | Échange du 2026-12-22 |
| 2026-12-22 | Préparation donnees.md | Plan | VALIDÉ | Décrire les entités, attributs, relations, cardinalités, contraintes, cycles de vie et traçabilité aux User Stories; conserver les ambiguïtés sans les trancher | Échange du 2026-12-22 |
| 2026-12-22 | Préparation donnees.md | Résultat | À REPRENDRE | Préciser l’auteur des changements de statut automatiques déclenchés par une action utilisateur | Échange du 2026-12-22 |
| 2026-12-22 | Correction donnees.md — auteur des changements automatiques | Plan | VALIDÉ | Préciser uniquement que l’auteur est l’utilisateur à l’origine de l’action déclenchante | Échange du 2026-12-22 |
| 2026-12-22 | Acceptation donnees.md après correction | Résultat | ACCEPTÉ | Précision conforme; les ambiguïtés restantes sont conservées sans décision arbitraire | Échange du 2026-12-22 |
| 2026-12-22 | Préparation architecture.md | Plan | VALIDÉ | Décrire l’architecture en couches, les composants, dépendances, sécurité, erreurs et organisation proposée des packages sans ajouter de technologie | Échange du 2026-12-22 |
| 2026-12-22 | Préparation architecture.md | Résultat | À REPRENDRE | Remplacer le sous-package domain/application par domain/candidature dans la section 8 | Échange du 2026-12-22 |
| 2026-12-22 | Correction architecture.md — sous-package candidature | Plan | VALIDÉ | Remplacer uniquement domain/application par domain/candidature dans la section 8 | Échange du 2026-12-22 |
| 2026-12-22 | Acceptation architecture.md après correction | Résultat | ACCEPTÉ | Correction du sous-package acceptée; aucune autre section modifiée | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, plan implementation | Plan | VALIDÉ | Package racine ma.stageflow; Java 21, Spring Boot 3.5.16, composants geres par BOM Boot, Maven 3.10.3; perimetre US-01 | Echange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, plan implementation avec precisions DemoAccountInitializer | Plan | VALIDÉ AVEC MODIFICATIONS | Implementer US-01; initialisation idempotente, references avant comptes, encodage, verification des rattachements, aucun mot de passe dans les logs | Echange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, plan de tests | Plan | VALIDÉ | Tests unitaires, integration et bout en bout relies a US01-CA01 a CA04; point de controle E2E uniquement en environnement de test | Echange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, contrats techniques du plan de tests | Plan | VALIDÉ | Accès résolu depuis les associations réelles; secrets demo fournis par environnement; tests HTTP couvrant cookies, CSRF, redirections et refus; starter-test scope test au socle | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, plan de correction des tests | Plan | VALIDÉ | Corriger le CSRF et CA03 E2E; vérifier les rattachements réels; scanner les secrets littéraux; renforcer le contrôle de session et corriger la matrice | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, corrections et preparation des tests | Résultat | ACCEPTÉ | Corrections et tracabilite acceptees; compilation et execution non effectuees, aucune validation par execution | Echange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, plan de correction conformité | Plan | VALIDÉ | Restreindre l’initialiseur aux profils demo/test; actualiser les traces de compilation et documenter les frontières architecturales et le mapping HTTP futur | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, correction conformité | Résultat | ACCEPTÉ | `DemoAccountInitializer` restreint aux profils demo/test; documentation actualisée; tests non relancés et aucune compilation exécutée pendant cette correction | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, exécution des tests | Plan | VALIDÉ | Exécuter `mvn test`; vérifier les 15 tests dans Surefire, distinguer build et tests et relier les résultats à CA01–CA04; aucune correction automatique | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, exécution initiale des tests | Résultat initial — historique conservé | BUILD FAILURE (13/15) | Exécution initiale : 15 tests, 13 réussis et 2 échoués; échec CSRF et faux positifs du scan. Ce résultat a été suivi d’un plan de correction validé et de la réexécution finale acceptée à 15/15 | Rapports Surefire initiaux; échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, correction des deux échecs et réexécution | Plan | VALIDÉ AVEC MODIFICATIONS | Autoriser les dispatchs ERROR sans relâcher CSRF; corriger le scan des secrets avec cas de régression; exécuter d’abord les tests ciblés puis `mvn test` | Échange du 2026-12-22 |
| 2026-12-22 | Sprint 1 - US-01, correction des deux échecs et réexécution | Résultat | ACCEPTÉ | Tests ciblés 3/3 réussis; suite complète `mvn test` 15/15 réussis; 0 échec, 0 erreur, 0 ignoré. Surefire confirme les résultats; CA01 à CA04 couvertes | Rapports `target/surefire-reports`; échange du 2026-12-22 |
| 2026-12-23 | Sprint 1 - US-01, journal IA | Résultat | ACCEPTÉ | Journal accepté; interventions humaines et de Codex distinguées, aucune interaction inventée, informations indisponibles marquées non documentées ou à confirmer | `sprints/US-01/AIlog.md`; échange du 2026-12-23 |
| 2026-12-23 | Sprint 1 - US-01, analyse SonarQube (lancée manuellement) | Résultat | ACCEPTÉ | Quality Gate local PASSED. Par : Hiba (pilote) | sprints/US-01/bilan.md |
| 2026-12-23 | Sprint 1 - US-01, bilan | Résultat | ACCEPTÉ | Bilan relu. Par : Hiba (pilote) | sprints/US-01/bilan.md |
| 2026-12-24 | Sprint 2 - US-02, plan d’implémentation | Plan | VALIDÉ AVEC MODIFICATIONS | Vérifier les droits sur toutes les offres de l’entreprise du tuteur; valider côté serveur les six champs obligatoires avec erreurs en français; mesurer au moins 60 % de couverture métier US-02; ajouter ArchUnit en portée test; consigner les risques | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, plan de tests | Plan | VALIDÉ AVEC MODIFICATIONS | Tester le refus de modifier ou resoumettre une offre soumise; couvrir la création pour une autre entreprise, l’anonyme, l’étudiant et le responsable; vérifier non-divulgation et absence de mutation; préciser les conditions et préserver les tests US-01 | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, contrats techniques des tests | Plan | VALIDÉ AVEC MODIFICATIONS | Définir et lister dans le compte rendu les méthodes d’OffreService et les champs d’historique; tester les vraies routes de production sans sonde | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, écriture initiale des tests | Résultat | À REPRENDRE | Demande de tests comportementaux unitaires CA01, CA03 et CA05; tests d’intégration CA01 à CA05; vérification des valeurs et de l’absence d’écriture invalide; erreur de transition en français distincte d’un refus 403/404; règle ArchUnit web sans dépendance persistance; indépendance CSRF et ordre des offres; mise à jour du registre | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, plan de correction des tests | Plan | VALIDÉ AVEC MODIFICATIONS | Ajouter des tests unitaires comportementaux du statut brouillon, de la transition soumise et de l’historique; comparer les données d’offre persistées plutôt que les pages HTML complètes | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, tests corrigés | Résultat | ACCEPTÉ | Tests comportementaux, intégration et bout en bout ajoutés selon les décisions; tests US-01 inchangés réussis 21/21; compilation US-02 en attente des types de production de l’étape d’implémentation | `sprints/US-02/tests.md`; échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, implémentation initiale | Résultat | À REPRENDRE | Ajouter des erreurs françaises et empêcher toute écriture pour titre ou lieu dépassant 160 caractères et description dépassant 4000 caractères | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, plan de correction des limites de longueur | Plan | VALIDÉ AVEC MODIFICATIONS | Couvrir les dépassements en création et modification de brouillon; comparer les données persistées et confirmer que le brouillon reste inchangé après chaque erreur; ne modifier aucun test existant | Échange du 2026-12-24 |
| 2026-12-24 | Sprint 2 - US-02, correction et résultat d’implémentation | Résultat | ACCEPTÉ | Limites titre/lieu 160 et description 4000 testées à la création et modification; erreurs françaises sans écriture; suite complète 40/40; couverture métier 94,57 % lignes et 76,47 % branches | `sprints/US-02/tests.md`; échange du 2026-12-24 |
| 2026-12-25 | Sprint 2 - US-02, analyse SonarQube manuelle | Résultat | À REPRENDRE | Quality Gate FAILED; 6 nouvelles issues; couverture 91,5 %; duplications 0 %. Issues signalées : constructeur à 8 paramètres, chaînes de redirection répétées et lambdas avec plusieurs appels pouvant lever une exception | Échange du 2026-12-25 |
| 2026-12-25 | Sprint 2 - US-02, plan de correction SonarQube | Plan | VALIDÉ | Regrouper les détails d’offre dans un objet-valeur; remplacer les redirections répétées par une constante; extraire les appels préalables des lambdas des tests US-02 sans modifier leurs vérifications; ne pas toucher aux issues US-01 | Échange du 2026-12-25 |
| 2026-12-25 | Sprint 2 - US-02, correction SonarQube | Résultat | ACCEPTÉ | Analyse manuelle après correction sur serveur local, projet StageFlow : Quality Gate PASSED, 0 nouvelle issue, couverture du nouveau code 91,6 % | Échange du 2026-12-25 |
| 2026-12-25 | Sprint 2 - US-02, exécution finale des tests | Résultat | ACCEPTÉ | `mvn clean verify` : 40 tests exécutés, 40 réussis, 0 échec, 0 erreur, 0 ignoré | `sprints/US-02/tests.md`; échange du 2026-12-25 |
| 2026-12-25 | Sprint 2 - US-02, bilan et journal IA | Résultat | ACCEPTÉ | Bilan et AIlog acceptés; CA01 à CA05 satisfaits; bornes métier de durée et de nombre de postes et correspondance du Quality Gate local avec celui du cours restent à confirmer | `sprints/US-02/bilan.md`, `sprints/US-02/AIlog.md`; échange du 2026-12-25 |
| 2026-12-25 | Sprint 2 - US-02, validation finale du sprint par le binôme | Résultat | ACCEPTÉ | Sprint vérifié après le push. Par : Aya (validation) | Pull request #2 |
| 2026-12-26 | Sprint 3 - US-03, tests complémentaires de `OffreExamenServiceTest` | Plan | VALIDÉ | Ajouter trois méthodes : un test paramétré pour acteur nul, acteur non authentifié et acteur authentifié sans nom; un compte persistant avec un rôle différent de `RESPONSABLE`; et un compte `RESPONSABLE` sans filière. Aucun test d’identifiant nul à cette étape | Échange du 2026-12-26 |
| 2026-12-26 | Sprint 3 - US-03, ajout des tests complémentaires du service | Revue du diff | ACCEPTÉ | Diff accepté avant l’exécution autorisée : trois méthodes ajoutées, dont un test paramétré avec trois cas. Cette acceptation porte sur les ajouts au test, pas sur un résultat d’exécution | `src/test/java/ma/stageflow/application/service/OffreExamenServiceTest.java`; échange du 2026-12-26 |
| 2026-12-26 | Sprint 3 - US-03, renforcement du test de l’historique | Plan | VALIDÉ AVEC MODIFICATIONS | Ajouter le parcours soumission, refus et nouvelle soumission; vérifier les trois événements, les auteurs rechargés, les dates dans l’intervalle et chronologiques, les statuts et les motifs après `flush()` puis `clear()` | Échange du 2026-12-26 |
| 2026-12-26 | Sprint 3 - US-03, test complémentaire et vérifications | Résultat | ACCEPTÉ | Test d’intégration 11/11; tests US-03 39/39 (4 domaine, 14 service, 11 intégration et 10 bout en bout); suite complète 79/79, 0 échec, 0 erreur, 0 ignoré. JaCoCo : 415/445 instructions (93,26 %), 111/119 lignes (93,28 %) et 24/26 branches (92,31 %). `target/jacoco.exec` est partagé; ces compteurs ne sont pas exclusivement propres à US-03. L’acceptation porte sur l’intervention technique, pas sur les documents en cours de revue | Rapports Surefire et JaCoCo sous `target/`, `sprints/US-03/tests.md`; échange du 2026-12-26 |
| 2026-12-26 | Sprint 3 - US-03, clôture documentaire | Plan | VALIDÉ | Actualiser le bilan, les tests, le journal IA et ce registre; préserver les limites sur le Quality Gate, la H2 manuelle et le lien Modifier; attendre l’acceptation documentaire du groupe | Échange du 2026-12-26 |
| 2026-12-26 | Sprint 3 - US-03, clôture documentaire | Résultat | ACCEPTÉ | Bilan, tests, AIlog et registre acceptés par le groupe; limites sur le Quality Gate, la H2 manuelle et le lien Modifier conservées | `sprints/US-03/bilan.md`, `sprints/US-03/tests.md`, `sprints/US-03/AIlog.md`; échange du 2026-12-26 |
| 2026-12-27 | Sprint 3 - US-03, durée estimée et pilote du sprint dans le bilan et le journal IA | Plan | VALIDÉ | Remplacer la section de durée par une estimation déclarative d’environ 3 heures de réalisation et de travail actif, sans chronométrage continu; ajouter Aya El Azzouzi comme pilote dans une section appropriée du journal IA | Échange du 2026-12-27 |
| 2026-12-28 | Sprint 3 - US-03, validation finale du sprint par le binôme | Résultat | ACCEPTÉ | Sprint vérifié après le push. Par : Salma (validation) | Pull request #3 |

### Résultat SonarQube rapporté — US-03

L’équipe a rapporté que l’analyse US-03 avait réussi. Le Quality Gate n’a pas été confirmé indépendamment; aucun statut `PASSED` n’est affirmé pour US-03. Références : `sprints/US-03/bilan.md`, `sprints/US-03/AIlog.md` et échange du 2026-12-26.

## 5. Gestion des corrections

Pour chaque décision `À REPRENDRE :` :

1. Identifier le problème.
2. Proposer un plan de correction.
3. Attendre la validation du nouveau plan.
4. Effectuer uniquement les corrections autorisées.
5. Présenter le résultat.
6. Attendre `ACCEPTÉ`.

Conserver l'historique des décisions précédentes.

## 6. Règle de mise à jour

Après chaque validation explicite du groupe, mettre à jour ce registre avec :

- La date.
- L'étape ou le sprint concerné.
- Le type de validation.
- La décision.
- Les éventuelles modifications demandées.
- La référence aux preuves disponibles.

Ne jamais enregistrer une validation qui n'a pas été explicitement donnée par le groupe.

Ne jamais modifier rétroactivement une décision sans conserver sa trace.
