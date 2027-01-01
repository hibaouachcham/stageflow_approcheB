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
| Sprint 4 | US-04 | Actualisation documentaire post-exécution wildcard acceptée explicitement | Oui | Oui pour la clôture antérieure, les résultats techniques antérieurs et l’actualisation documentaire courante | Résultats historiques 22/23 puis 23/23, exécution CA03 séparée 2/2 et ciblée historique 25/25 conservés. Dernière suite complète ciblée : 26/26; l’exécution wildcard distincte du 31/12/2026 est rapportée à 7/7, sans acceptation technique distincte consignée. Rapport JaCoCo dédié courant : quatre classes, 64/68 lignes (94,12 %) et 16/16 branches (100 %). La suite globale distincte reste `BUILD FAILURE` (103/104), échec hors US-04. SonarQube reste BLOQUÉ; durées antérieures non consignées et durée totale non déterminable |
| Sprint 5 | US-05 | Livrables de clôture préparés; en attente d’acceptation documentaire | Oui | Oui pour l’implémentation, les tests ciblés, la vérification Maven/JaCoCo et le résultat SonarQube | Durée déclarée : 2 h sur 3 h maximum. `mvn clean verify` : 127/127; tests US-05 : 19/19; JaCoCo global : 91,57 % lignes et 77,27 % branches; SonarQube : Quality Gate Passed, couverture nouveau code 96,5 %, duplications 0 %, nouveaux problèmes 0, hotspots 0. Les livrables de clôture attendent l’examen et l’acceptation explicite du groupe |
| Sprint 6 | US-06 | Bilan et AIlog pr?par?s; reprises documentaires en cours | Oui | Oui pour l?impl?mentation, les tests, la couverture et le r?sultat SonarQube PASSED communiqu? par le groupe | `sprints/US-06/tests.md`, `sonar.md`, `bilan.md`, `AIlog.md`; tests cibl?s 15/15; test d?offre temporel 1/1; `mvn clean verify` 142/142; JaCoCo US-06 77/90 lignes (85,56 %) et 15/25 branches (60 %); Sonar PASSED, 0 issue, 82,6 %/132 nouvelles lignes, duplications 0 %, hotspots 0; test clavier manuel r?ussi |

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
| 2026-12-29 | Sprint 4 - US-04, plan d’implémentation | Plan | VALIDÉ AVEC MODIFICATIONS | Conserver `Authentication` dans le service selon le patron existant de `OffreExamenService`; sécuriser la route avec le rôle `ETUDIANT`; recherche bornée à la filière du compte, au statut publié, et aux filtres prévus | Échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, plan de tests | Plan | VALIDÉ AVEC MODIFICATIONS | Couvrir explicitement le mot-clé présent uniquement dans le titre, uniquement dans la description, ou dans aucun des deux champs | Échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, écriture des tests | Résultat | ACCEPTÉ | Trois fichiers de tests créés; 19 cas prévus; aucune assertion exécutée avant l’implémentation, car le service et l’opération de port correspondants n’existent pas encore | `src/test/java/ma/stageflow/application/service/OffreConsultationServiceTest.java`, `src/test/java/ma/stageflow/testing/OffreConsultationIntegrationTest.java`, `src/test/java/ma/stageflow/testing/OffreConsultationEndToEndTest.java`; échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, implémentation fonctionnelle | Résultat | ACCEPTÉ | Implémentation de la consultation et du filtrage acceptée selon le plan validé; aucune dépendance supplémentaire | Échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, correction de l’échappement des filtres `LIKE` | Plan | VALIDÉ AVEC MODIFICATIONS | Échapper `!`, `%`, `_` dans cet ordre, ajouter `ESCAPE '!'` aux trois expressions et ajouter des cas d’intégration H2 positifs et négatifs sans modifier les tests acceptés | Échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, correction des jokers dans la recherche | Résultat | ACCEPTÉ | Échappement appliqué dans l’ordre validé; quatre tests H2 créés; tests non exécutés à la demande du groupe | `OffreRepository.java`, `OffreWorkflowRepositoryAdapter.java`, `OffreRechercheWildcardIntegrationTest.java`; échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, correction de l’assertion end-to-end CA03 | Plan | VALIDÉ AVEC MODIFICATIONS | Donner des titres distincts aux trois offres pour vérifier séparément l’inclusion de `matching` et l’exclusion de `otherLocation` et `otherKeyword`; préserver code de production et autres tests | Échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, correction de l’assertion end-to-end CA03 | Résultat | ACCEPTÉ | Titres rendus distincts; assertion corrigée sans modifier les autres tests ni la production; tests non relancés à cette étape | `src/test/java/ma/stageflow/testing/OffreConsultationEndToEndTest.java`; échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, exécution des tests | Résultat | ACCEPTÉ | Compilation production et tests réussie; 23 tests réussis, 0 échec, 0 erreur, 0 ignoré; `BUILD SUCCESS` | `sprints/US-04/bilan.md`, rapports Surefire sous `target/surefire-reports`; échange du 2026-12-29 |
| 2026-12-29 | Sprint 4 - US-04, compte rendu de disponibilité SonarQube | Résultat | ACCEPTÉ | Compte rendu accepté avec statut BLOQUÉ : scanner installé, aucun serveur accessible, configuration du serveur et paramètres projet non définis, analyse non exécutée et aucun rapport produit | `sprints/US-04/bilan.md`; échange du 2026-12-29 |
| 2026-12-30 | Sprint 4 - US-04, plan d’exécution ciblée des deux tests CA03 lieu seul | Plan | VALIDÉ | Cibler uniquement les méthodes `OffreConsultationIntegrationTest#ca03LocationOnlyFilterMatchesSubstringAndExcludesOtherLocations` et `OffreConsultationEndToEndTest#ca03LocationOnlyFilterReturnsMatchingPublishedOffersOnly`; 2 tests prévus | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, exécution ciblée des deux tests CA03 lieu seul | Résultat | ACCEPTÉ | Compilation réussie; 2 tests exécutés et réussis, 0 échec, 0 erreur, 0 ignoré; `BUILD SUCCESS`; durée Maven 1 min. Le cycle Maven a exécuté `jacoco:prepare-agent`; aucun rapport JaCoCo HTML/XML n’a été généré | `target/surefire-reports/ma.stageflow.testing.OffreConsultationIntegrationTest.txt`, `target/surefire-reports/ma.stageflow.testing.OffreConsultationEndToEndTest.txt` et rapports XML associés; échange du 2026-12-30 |
| Date non consignée | Sprint 4 - US-04, clôture documentaire antérieure | Résultat | ACCEPTÉ | Le groupe a explicitement confirmé l’acceptation du bilan documentaire final antérieur. La date n’est pas consignée dans les traces disponibles; aucune date n’est inférée | Échange d’acceptation du groupe; `sprints/US-04/bilan.md` |
| 2026-12-30 | Sprint 4 - US-04, plan de génération du rapport JaCoCo métier | Plan | VALIDÉ | Vérifier Surefire, exécuter distinctement la suite globale et les quatre classes US-04 avec un fichier de couverture isolé, puis produire le rapport limité à deux classes métier | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, configuration `report-business-us04` | Résultat | ACCEPTÉ | Exécution ajoutée au POM; données lues depuis `target/jacoco-us04.exec`; sorties HTML/XML dédiées; aucune autre configuration modifiée | `pom.xml`; échange d’acceptation du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, plan d’actualisation documentaire après JaCoCo | Plan | VALIDÉ | Actualiser exclusivement `AIlog.md`, `tests.md`, `bilan.md` et `validations.md`; conserver les résultats distincts, les validations antérieures, SonarQube BLOQUÉ et les durées non consignées | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, résultats ciblés US-04 et rapport JaCoCo métier | Résultat | ACCEPTÉ | Les quatre classes US-04 : 25/25, 0 échec, 0 erreur, 0 ignoré; rapport JaCoCo `BUILD SUCCESS`, deux classes, 35/39 lignes (89,74 %) et 16/16 branches (100 %). Ces taux ne concernent que les deux classes incluses. La suite globale distincte reste `BUILD FAILURE` à 103/104, avec un échec hors US-04; cette validation ne la présente pas comme réussie | Rapports Surefire sous `target/surefire-reports`; rapports `target/site/jacoco-business-us04/`; échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, acceptation finale de la clôture documentaire | Résultat | ACCEPTÉ | Le groupe a accepté les quatre livrables documentaires : `sprints/US-04/AIlog.md`, `sprints/US-04/tests.md`, `sprints/US-04/bilan.md` et `validations.md` | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, plan de correction des Code Smells des tests | Plan | VALIDÉ AVEC MODIFICATIONS | Corrections autorisées uniquement dans `OffreConsultationServiceTest.java`, `OffreConsultationEndToEndTest.java` et `OffreRechercheWildcardIntegrationTest.java`; préserver les scénarios, assertions et critères d’acceptation, sans modifier la production ni les fichiers US-03 | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, procédure applicable aux corrections | Prérequis | VALIDÉ AVEC MODIFICATIONS | Le groupe autorise l’application de la section 7 de `.agents/skills/etape/SKILL.md` comme procédure de remplacement, `etapes/correction.md` étant absent; périmètre limité aux trois tests US-04 et à la présente trace dans `validations.md` | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, extension de la couverture dédiée | Plan | VALIDÉ AVEC MODIFICATIONS | Ajouter `ca02NoMatchingKeywordShowsEmptyState` et inclure `OffreEtudiantController` et `SecurityConfiguration` au rapport `report-business-us04`; conserver le fichier d’exécution dédié et les chemins de rapports, sans lancer SonarQube | Échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, exécution ciblée étendue et JaCoCo | Résultat | ACCEPTÉ | Dernière suite ciblée : 26/26 réussis, 0 échec, 0 erreur, 0 ignoré (`BUILD SUCCESS`); répartition 12/4/6/4, durée 1 min 03 s. Rapport dédié : quatre classes, 64/68 lignes (94,12 %) et 16/16 branches (100 %), généré en 2,341 s. Les lignes 44, 54 et 59–60 non couvertes de `OffreWorkflowRepositoryAdapter` correspondent à des méthodes historiques hors du parcours étudiant US-04. Suite globale distincte : 103/104, `BUILD FAILURE`. SonarQube n’a pas été lancé; statut BLOQUÉ faute de `SONAR_TOKEN` au précontrôle | Rapports Surefire sous `target/surefire-reports`; `target/site/jacoco-business-us04/index.html`; `target/site/jacoco-business-us04/jacoco.xml`; échange du 2026-12-30 |
| 2026-12-30 | Sprint 4 - US-04, plan d’actualisation documentaire après JaCoCo étendu | Plan | VALIDÉ AVEC MODIFICATIONS | Actualiser uniquement `AIlog.md`, `tests.md`, `bilan.md` et le présent registre; préserver les résultats historiques et les durées, consigner 26/26 et les compteurs JaCoCo étendus, laisser SonarQube BLOQUÉ et attendre l’acceptation documentaire | Échange du 2026-12-30 |
| 2026-12-31 | Sprint 4 - US-04, plan d’actualisation après l’exécution wildcard | Plan | VALIDÉ | Documenter l’exécution distincte de `OffreRechercheWildcardIntegrationTest` à 7/7, mettre à jour les méthodes de test wildcard courantes et préserver le résultat de la suite complète ciblée à 26/26, sans enregistrer d’acceptation du résultat 7/7 | Échange du 2026-12-31 |
| 2026-12-31 | Sprint 4 - US-04, validation finale du sprint par le binôme | Résultat | ACCEPTÉ | Sprint vérifié après le push. Par : hiba (validation) | Pull request #4 |
| 2026-12-31 | Sprint 5 - US-05, compte rendu SonarQube | Résultat | ACCEPTÉ | Le groupe accepte les résultats communiqués : Quality Gate Passed, couverture du nouveau code 96,5 %, duplications 0 %, nouveaux problèmes 0 et Security Hotspots 0. Les avertissements `sonar.java.libraries` vide et `Missing blame information` sont conservés comme limites expliquées; aucune correction de fichier ni aucun commit n’est demandé ici | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 5 - US-05, plan de clôture documentaire | Plan | VALIDÉ | Créer `sprints/US-05/tests.md`, `sprints/US-05/bilan.md` et `sprints/US-05/AIlog.md`, puis compléter le présent registre; consigner la durée réelle déclarée de 2 h, les résultats acceptés et les limites connues. Ne modifier aucune source, aucun test, `pom.xml` ni autre dossier de sprint; aucun commit ni push | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 5 - US-05, livrables de clôture documentaire | Résultat | EN ATTENTE | Les documents ont été préparés conformément au plan validé. La clôture documentaire et le sprint ne sont pas marqués acceptés avant examen explicite du groupe | `sprints/US-05/tests.md`, `sprints/US-05/bilan.md`, `sprints/US-05/AIlog.md`; présent registre |
| 2026-12-31 | Sprint 5 - US-05, livrables de clôture documentaire | Résultat | ACCEPTÉ | Documents examinés et acceptés par le groupe | `sprints/US-05/` |
| 2026-12-31 | Sprint 5 - US-05, validation finale du sprint par le binôme | Résultat | ACCEPTÉ | Sprint vérifié après le push. Par : Aïcha (validation) | Pull request #5 |

### Résultat SonarQube rapporté — US-03

L’équipe a rapporté que l’analyse US-03 avait réussi. Le Quality Gate n’a pas été confirmé indépendamment; aucun statut `PASSED` n’est affirmé pour US-03. Références : `sprints/US-03/bilan.md`, `sprints/US-03/AIlog.md` et échange du 2026-12-26.

| 2026-12-31 | Sprint 6 - US-06, plan d’implémentation | Plan | VALIDÉ AVEC MODIFICATIONS | Durée maximale 3 h; périmètre CA01-CA04; contrôles du rôle TUTEUR et de l’entreprise via `requireTutorApplication`; transitions strictes et historique transactionnel; interface française clavier; CSRF conservé | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, plan de tests | Plan | VALIDÉ AVEC MODIFICATIONS | Préciser les données, résultats, conditions; couvrir les refus de transitions, états retirés, identifiants inexistants, anonymat et CSRF; isolation H2 distincte; aucune modification de test existant | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, tests écrits et résultat initial | Résultat | À REPRENDRE | Corrections demandées aux stubbings, contrôles transactionnels JdbcTemplate, CSRF des POST refusés, refus anonyme/états terminaux et portée du contrôle clavier | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, correction des tests et résultat initial | Résultat | ACCEPTÉ | Tous les cas conservés; mocks créés avant stubbing; deux contrôles de périmètre; flush/clear avant lectures et écritures JDBC; CSRF refusé et statuts inchangés vérifiés. Exécution toujours bloquée par les deux classes de production absentes; aucun test exécuté | `sprints/US-06/tests.md`; échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, implémentation et correction UI | Résultat | À REPRENDRE | Afficher les statuts de candidature en français, servir une page candidature introuvable distincte avec HTTP 404, ajouter le lien tuteur à l’accueil | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, implémentation corrigée | Résultat | ACCEPTÉ | Les statuts localisés, la vue d’erreur distincte en 404 et le lien d’accueil tuteur sont acceptés; les valeurs envoyées par le formulaire et les tests restent inchangés | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, exécution formelle ciblée des tests | Résultat | ACCEPTÉ | `BUILD SUCCESS`; 11 tests exécutés, 11 réussis, 0 échec, 0 erreur, 0 ignoré. Détail : unitaire 5/5, intégration 3/3, bout en bout 3/3 | `sprints/US-06/tests.md`; rapports `target/surefire-reports/TEST-*CandidatureTraitement*` |
| 2026-12-31 | Sprint 6 - US-06, exécution complète et couverture JaCoCo | Résultat | EN ATTENTE | Première exécution `clean verify` : 137 réussis, 1 erreur environnementale dans RepositorySecretScanTest à cause de la sortie d’avertissement du fichier d’exclusions Git inaccessible. Relance avec `XDG_CONFIG_HOME` isolé : `BUILD SUCCESS`, 138/138. Couverture des quatre classes US-06 : 73/90 lignes et 15/25 branches. Aucun code ni test modifié | `sprints/US-06/tests.md`; `target/site/jacoco/jacoco.xml`; rapports Surefire |
| 2026-12-31 | Sprint 6 - US-06, exécution complète et couverture JaCoCo | Résultat | ACCEPTÉ | La suite complète 138/138 et les couvertures détaillées des classes US-06 sont acceptées | `sprints/US-06/tests.md`; échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, plan SonarQube | Plan | VALIDÉ AVEC MODIFICATIONS | Cible : serveur local `http://localhost:9000`, projet `StageFlow`; analyse exécutée par le groupe. Aucun lancement par l’agent, aucun jeton demandé, aucun changement code/POM. Attendre les résultats avant de créer `sprints/US-06/sonar.md` | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, première analyse SonarQube | Résultat | À REPRENDRE | Quality Gate FAILED; 13 nouvelles issues; couverture 76,9 % (seuil 80 %); duplications 0 %; hotspots 0. Le groupe demande les corrections détaillées dans `sprints/US-06/sonar.md` et précise qu’il relancera l’analyse lui-même | Résultat SonarQube communiqué par le groupe le 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, plan de reprise SonarQube | Plan | VALIDÉ | Constante de vue, assertions et lambdas refactorisées sans supprimer de vérification, nouveau test domaine/service; pas de POM ni tests antérieurs; relancer tests US-06 et `mvn clean verify` | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, tests après reprise Sonar | Résultat | À REPRENDRE | Tests ciblés US-06 et nouveau test : 15/15. `mvn clean verify` : 141/142; test préexistant `OffreExamenIntegrationTest.ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear` échoue sur la borne temporelle à la ligne 221. Aucun test antérieur modifié. Cause probable H2/precision `Instant`, à confirmer par une correction de production | `sprints/US-06/tests.md`; `sprints/US-06/sonar.md`; Surefire |
| 2026-12-31 | Sprint 6 - US-06, plan de correction précision des historiques | Plan | VALIDÉ | Normaliser les instants d’historique à la microseconde dans les entités d’historique d’offre et de candidature; vérifier d’abord le test existant en échec, puis les tests US-06 et la suite complète. Aucun test modifié | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, correction de précision et tests | Résultat | ACCEPTÉ | Dates d’historique normalisées à la microseconde. Test préexistant ciblé 1/1, tests US-06 15/15, suite `clean verify` 142/142. JaCoCo des quatre classes US-06 : 85,56 % lignes et 60 % branches. Aucun test modifié | `sprints/US-06/tests.md`; `sprints/US-06/sonar.md`; rapports Surefire et JaCoCo |
| 2026-12-31 | Sprint 6 - US-06, nouvelle analyse SonarQube manuelle | Résultat | PASSED communiqué | Le groupe rapporte Quality Gate PASSED, 0 nouvelle issue, couverture 82,6 % sur 132 nouvelles lignes, duplications 0 %, hotspots 0 | `sprints/US-06/sonar.md`; échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, plan de clôture documentaire | Plan | VALIDÉ AVEC MODIFICATIONS | Créer `bilan.md` et `AIlog.md`; consigner durée réelle 3 h/3 h maximum et test manuel clavier réussi (Soumise → En étude → Retenue, messages français, focus visible); actualiser le registre sans anticiper l’acceptation documentaire | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, bilan et AIlog | Résultat | ACCEPTÉ | Livrables documentaires acceptés après intégration des précisions sur l’analyse Sonar intermédiaire, la reprise de la ligne 127 et l’outil/modèle IA | `sprints/US-06/sonar.md`; `sprints/US-06/bilan.md`; `sprints/US-06/AIlog.md` |
| 2026-12-31 | Sprint 6 - US-06, plan de reprise de l’issue Sonar ligne 127 | Plan | VALIDÉ | Remplacer l’expression `assertTrue(missingCsrf.statusCode() == 403)` par `assertEquals(403, missingCsrf.statusCode())`; ne rien changer d’autre dans le code | Échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, correction de l’issue Sonar ligne 127 | Résultat | ACCEPTÉ | Assertion remplacée comme validé; test ciblé réussi 1/1; aucune autre modification de code | `sprints/US-06/sonar.md`; échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, acceptation documentaire | Résultat | ACCEPTÉ | Le groupe accepte les corrections documentaires de SonarQube, du bilan, de l’AIlog et du registre | `sprints/US-06/sonar.md`; `sprints/US-06/bilan.md`; `sprints/US-06/AIlog.md`; échange du groupe du 2026-12-31 |
| 2026-12-31 | Sprint 6 - US-06, validation finale du sprint par le binôme | Résultat | ACCEPTÉ | Sprint vérifié après le push. Par : Aya (validation) | Pull request #6 |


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
