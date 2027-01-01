# Plan de tests — US-06

## Périmètre

Vérifier uniquement US06-CA01 à US06-CA04 : transitions de candidature, périmètre du tuteur par entreprise et historique complet. US-07 et US-08 sont exclus. Aucun test existant ne sera modifié.

## Données communes

- Comptes fictifs préchargés : `tuteur-alpha` (entreprise ALPHA), `tuteur-beta` (entreprise BETA), `etudiant-info` et responsables nécessaires à la publication.
- Créer des offres et candidatures dédiées par test avec des identifiants uniques; les candidatures sont d’abord `SOUMISE`.
- Pour les scénarios de statut, établir les statuts de départ par le cas d’usage de traitement, sauf les statuts terminaux ou retirés qui seront préparés directement en base de test.
- Une candidature de l’entreprise ALPHA et une candidature de l’entreprise BETA servent à vérifier le cloisonnement.

## Tests unitaires — `CandidatureTraitementServiceTest`

**Conditions :** JUnit 5 et Mockito, sans contexte Spring ni base de données. Le port de traitement et `AccessScopeService` sont simulés.

| Cas | Données et action | Résultat attendu | CA |
|---|---|---|---|
| Transitions valides | Candidature soumise puis en étude; acteur tuteur propriétaire | `EN_ETUDE`, puis `RETENUE` ou `REFUSEE`; chaque transition transmet l’acteur, l’instant et les deux statuts au port de persistance | CA01, CA02, CA04 |
| Transitions invalides | Essayer `SOUMISE → RETENUE/REFUSEE`, `EN_ETUDE → SOUMISE`, puis depuis `RETENUE`/`REFUSEE` vers tout autre statut | Exception fonctionnelle en français; aucune sauvegarde ni entrée d’historique | CA01, CA02, CA04 |
| Candidature retirée | Traiter une candidature `RETIREE` | Refus fonctionnel en français; aucun changement ni historique | CA01–CA04 |
| Identifiant absent | Traiter un UUID inexistant | Refus sans sauvegarde ni historique | CA03, CA04 |
| Périmètre et rôle | Acteur anonyme ou tuteur d’une autre entreprise | Accès refusé avant mutation; aucun historique | CA03, CA04 |

## Tests d’intégration — `CandidatureTraitementIntegrationTest`

**Conditions :** contexte Spring Boot, profil `test`, H2 isolée `stageflow_candidature_traitement_integration`, transaction de test. Les données de démonstration sont fictives; les lignes nécessaires sont créées avec les services et dépôts existants.

| Cas | Données et action | Résultat attendu | CA |
|---|---|---|---|
| Liste filtrée | Une candidature ALPHA et une BETA; lister comme `tuteur-alpha` | La liste contient uniquement la candidature ALPHA | CA03 |
| Deux transitions | Candidature ALPHA; `SOUMISE → EN_ETUDE → RETENUE` avec `tuteur-alpha` | Statut final `RETENUE`; exactement deux historiques avec auteur `tuteur-alpha`, dates non nulles et couples `SOUMISE/EN_ETUDE`, `EN_ETUDE/RETENUE` | CA01, CA02, CA04 |
| Sortie alternative | Candidature en étude; transition vers `REFUSEE` | Statut et une entrée d’historique corrects | CA02, CA04 |
| Refus sans effet | Toutes transitions interdites, candidature retirée, UUID absent, anonyme et tuteur BETA sur candidature ALPHA | Statut et nombre d’historiques inchangés | CA01–CA04 |

## Tests bout en bout — `CandidatureTraitementEndToEndTest`

**Conditions :** serveur HTTP Spring Boot, profil `test`, H2 isolée `stageflow_candidature_traitement_e2e`, session HTTP par acteur. Chaque POST valide le jeton CSRF obtenu depuis le formulaire; un cas envoie volontairement un POST sans jeton.

| Cas | Données et action | Résultat attendu | CA |
|---|---|---|---|
| Liste du tuteur | Connexion `tuteur-alpha`, candidatures ALPHA et BETA, GET de la liste | Seule ALPHA est visible dans le HTML | CA03 |
| Traitement valide | Obtenir le formulaire et son jeton; traiter ALPHA en étude, puis retenue | Réponses de succès/redirection; statut final retenu et deux historiques complets | CA01, CA02, CA04 |
| Requête interdite | Tuteur BETA sur candidature ALPHA, rôle étudiant, session anonyme, POST sans CSRF, UUID absent | Accès refusé ou rejet HTTP; aucune mutation ni nouvelle entrée d’historique | CA03, CA04 |
| Transitions interdites | Soumise vers retenue/refusée, en étude vers soumise, et transitions depuis retenue/refusée; candidature retirée | Message français pour les refus fonctionnels; statut et historique inchangés | CA01, CA02, CA04 |
| Clavier et français | Le test automatisé vérifie la présence de libellés français et d’un bouton de soumission; l’usage au clavier sera vérifié manuellement avec Tab et Entrée | Libellés et bouton présents dans le HTML; vérification manuelle que le formulaire est utilisable sans souris | CA01, CA02 |

## Commandes prévues

- Avant implémentation : `mvn -Dtest=CandidatureTraitementServiceTest,CandidatureTraitementIntegrationTest,CandidatureTraitementEndToEndTest test`.
- Après implémentation, exécuter la même commande ciblée puis `mvn test` selon les validations ultérieures.

Les résultats ne seront consignés qu’après exécution réelle des commandes.

## Exécution initiale avant implémentation

- Commande : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" "-Dtest=CandidatureTraitementServiceTest,CandidatureTraitementIntegrationTest,CandidatureTraitementEndToEndTest" test`.
- Résultat : `BUILD FAILURE` pendant `testCompile`; 8 erreurs de compilation, toutes dues à l’absence de `CandidatureTraitementService` et `CandidatureTraitementRepository`, qui appartiennent à l’implémentation encore à réaliser. Aucun test n’a été exécuté.
- La compilation de production s’est terminée avant l’échec de compilation des nouveaux tests. Aucun test existant n’a été modifié.
- Après corrections demandées à l’étape 3, la même commande a été relancée : compilation de production réussie sans recompilation, puis même échec de `testCompile` sur les deux types de production absents; aucun test exécuté.
- Exécution formelle après acceptation de l’implémentation : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" "-Dtest=CandidatureTraitementServiceTest,CandidatureTraitementIntegrationTest,CandidatureTraitementEndToEndTest" test` — `BUILD SUCCESS`; 11 tests exécutés, 11 réussis, 0 échec, 0 erreur, 0 ignoré. Détail Surefire : service 5/5, bout en bout 3/3, intégration 3/3. Cette étape attend l’acceptation explicite du résultat.
- Traçabilité des tests US-06 : US06-CA01 — transition soumise vers en étude; US06-CA02 — transitions depuis en étude vers retenue ou refusée et refus des autres transitions; US06-CA03 — liste limitée à l’entreprise du tuteur, refus hors entreprise et rôle incorrect; US06-CA04 — deux historiques avec auteur, date et anciens/nouveaux statuts, aucun historique lors d’un refus. Les cas anonymous, CSRF absent, candidature retirée et identifiant inconnu vérifient également l’absence de mutation.

## Exécution complète et couverture JaCoCo

- Première exécution complète : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" clean verify` — `BUILD FAILURE`; 138 tests, 137 réussis, 0 échec d’assertion, 1 erreur. `RepositorySecretScanTest` a reçu la sortie d’avertissement Git « unable to access .../.config/git/ignore: Permission denied » de `git ls-files` et l’a interprétée comme un chemin, causant `InvalidPathException`.
- Relance complète avec `XDG_CONFIG_HOME` réglé pour le seul processus Maven vers `C:\Users\hp\Desktop\stageflow_approcheB\target\codex-empty-xdg` : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" clean verify` — `BUILD SUCCESS`; 138 tests, 138 réussis, 0 échec, 0 erreur, 0 ignoré. Aucun fichier de code ou test n’a été modifié pour cette relance.
- Différence avec l’exécution ciblée initiale : les 11 tests US-06 passent également dans la suite complète de 138 tests. La première suite ciblée avant implémentation n’avait pas exécuté de test, car `testCompile` échouait sur les classes de production alors absentes; la première suite ciblée après implémentation a ensuite réussi 11/11.

Couverture issue de `target/site/jacoco/jacoco.xml` généré par `clean verify` :

| Classe de production | Lignes couvertes / total | Branches couvertes / total |
|---|---:|---:|
| `CandidatureTraitementService` | 22/28 (78,57 %) | 10/18 (55,56 %) |
| `CandidatureTraitementRepositoryAdapter` | 13/13 (100 %) | 2/4 (50 %) |
| `HistoriqueStatutCandidature` | 9/14 (64,29 %) | Aucune branche |
| `TuteurCandidatureController` | 29/35 (82,86 %) | 3/3 (100 %) |
| `Candidature` (partagée avec US-05) | 27/30 (90 %) | 14/21 (66,67 %) |
| `CandidatureRepository` (partagé avec US-05) | N/A | Aucune branche |

Pour les quatre classes créées spécifiquement pour le traitement US-06, le total agrégé est de 73/90 lignes (81,11 %) et 15/25 branches (60 %). Les classes partagées sont présentées séparément. L’acceptation de cette étape reste en attente.

## Vérification après reprise du premier résultat SonarQube

- Tests ciblés US-06 et nouveau test domaine/service : `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" "-Dtest=CandidatureTraitementServiceTest,CandidatureTraitementDomainServiceTest,CandidatureTraitementIntegrationTest,CandidatureTraitementEndToEndTest" test` — `BUILD SUCCESS`; 15 tests, 15 réussis, 0 échec, 0 erreur, 0 ignoré.
- Suite complète avec `XDG_CONFIG_HOME` isolé : `mvn clean verify` a échoué avec 142 tests, 141 réussis, 1 échec, 0 erreur, 0 ignoré. Échec hors US-06 : `OffreExamenIntegrationTest.ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear`, assertion de date d’historique hors intervalle à la ligne 221. Aucun test des sprints précédents n’a été modifié.
- Cause probable à confirmer : précision/arrondi lors de la persistance des `Instant` d’historique dans H2 autour de la borne temporelle du scénario. Le test compare le temps persisté avec un `scenarioFinishedAt` pris immédiatement après les transitions.
- Aucun nouveau rapport JaCoCo n’a été produit par cet `verify` échoué, car les objectifs de rapport s’exécutent après la phase des tests. SonarQube n’a pas été relancé; il reste à la charge du groupe après la reprise acceptée.

## Résultat après correction de précision des dates

- `OffreExamenIntegrationTest#ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear` — `BUILD SUCCESS`, 1/1.
- Tests ciblés US-06 et nouveau test domaine/service — `BUILD SUCCESS`, 15/15.
- `mvn clean verify` avec `XDG_CONFIG_HOME` isolé pour supprimer l’avertissement Git parasite — `BUILD SUCCESS`, 142 tests réussis, 0 échec, 0 erreur, 0 ignoré. Le test d’offre précédent réussit dans la suite complète; aucun test n’a été modifié.
- JaCoCo global : `target/site/jacoco/jacoco.xml`. Couverture après reprise :

| Classe de production | Lignes couvertes / total | Branches couvertes / total |
|---|---:|---:|
| `CandidatureTraitementService` | 22/28 (78,57 %) | 10/18 (55,56 %) |
| `CandidatureTraitementRepositoryAdapter` | 13/13 (100 %) | 2/4 (50 %) |
| `HistoriqueStatutCandidature` | 13/14 (92,86 %) | Aucune branche |
| `TuteurCandidatureController` | 29/35 (82,86 %) | 3/3 (100 %) |
| Quatre classes US-06 agrégées | 77/90 (85,56 %) | 15/25 (60 %) |
| Classes partagées : `Candidature`, `HistoriqueStatut` | 46/48 (95,83 %) | 15/21 (71,43 %) |

Cette couverture est JaCoCo locale; elle ne remplace pas le résultat SonarQube. Le groupe relancera lui-même SonarQube. Résultat de la reprise en attente d’acceptation.
