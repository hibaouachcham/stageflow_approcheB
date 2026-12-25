# Sprint US-02 — Tests

## Contrats techniques

`OffreServiceContractTest` documente les signatures de service attendues :

| Méthode | Signature |
|---|---|
| `creerOffre` | `Offre creerOffre(Authentication acteur, OffreCommand commande)` |
| `modifierBrouillon` | `Offre modifierBrouillon(Authentication acteur, UUID offreId, OffreCommand commande)` |
| `soumettreBrouillon` | `Offre soumettreBrouillon(Authentication acteur, UUID offreId)` |

`OffreCommand` contient `titre`, `description`, `filiereCiblee`, `dureeSemaines`, `lieu` et `nombrePostes`.

L’historique `HistoriqueStatut` doit exposer `getAuteur(): User`, `getDateHeure(): Instant`, `getAncienStatut(): StatutOffre` et `getNouveauStatut(): StatutOffre`.

## Matrice de traçabilité

| Critère | Tests | Vérification prévue |
|---|---|---|
| US02-CA01 | `OffreTest#creationInitializesAllOfferDataAndDraftStatus`; `OffreWorkflowIntegrationTest#creationPersistsRequiredFieldsAndDraftStatus`; `OfferFlowEndToEndTest#creationValidatesAllSixRequiredFieldsInFrenchWithoutPersistence` | Les six champs sont vérifiés et l’état initial vaut `BROUILLON`; chacun des champs manquants est rejeté sans hausse du nombre d’offres persistées. |
| US02-CA02 | `OffreWorkflowIntegrationTest#modificationPersistsChangedValuesAndKeepsDraftStatus`; `OfferFlowEndToEndTest#createEditSubmitAndRejectChangesAfterSubmission` | Les nouvelles valeurs sont relues depuis H2; l’état reste brouillon avant soumission. Un second tuteur de la même entreprise peut modifier. |
| US02-CA03 | `OffreTest#submissionChangesDraftToSubmitted`; `OffreWorkflowIntegrationTest#submissionPersistsSubmittedStatusAndCompleteHistory`; `createEditSubmitAndRejectChangesAfterSubmission` | Transition `BROUILLON` → `SOUMISE`; toute modification ou resoumission ultérieure renvoie une erreur de formulaire en français, jamais 403/404, sans changement des données d’offre. |
| US02-CA04 | `OffreWorkflowIntegrationTest#tutorFromAnotherCompanyCannotChangeOrSubmitOfferAndNoDataChanges`; `OfferFlowEndToEndTest#usersOutsideTutorRoleAndCompanyCannotCreateOrAccessOffers` | Refus d’un tuteur d’une autre entreprise et d’un étudiant, responsable ou visiteur anonyme; l’entreprise reçue du client ne remplace pas celle du tuteur; aucune donnée d’offre n’est divulguée ou modifiée. |
| US02-CA05 | `OffreTest#submissionHistoryStoresActorTimeAndBothStatuses`; `OffreWorkflowIntegrationTest#submissionPersistsSubmittedStatusAndCompleteHistory` | Auteur, date, ancien statut `BROUILLON` et nouvel état `SOUMISE` vérifiés sur l’historique en mémoire et après relecture depuis H2. |
| Architecture | `OfferArchitectureTest` (3 règles) | Le domaine ne dépend pas des couches externes; l’application ne dépend pas du web; le web ne dépend pas de la persistance. |
| Limites de longueur | `OfferLengthValidationEndToEndTest#creationRejectsOverlongTitleDescriptionAndLocationWithoutPersistence`; `modificationRejectsOverlongTitleDescriptionAndLocationWithoutChangingDraft` | Création et modification refusent titre/lieu > 160 et description > 4000 avec message français; aucune offre n’est créée et le brouillon existant est comparé champ par champ avant/après. |

Les tests HTTP exercent les vraies routes `/offres`, `/offres/{id}/modifier` et `/offres/{id}/soumettre`, sans sonde. Chaque POST récupère un jeton CSRF frais depuis la page publique `/login`; les tests ne réutilisent pas de jeton fixe. Les scénarios utilisent des identifiants de données uniques et retrouvent l’offre par son titre; ils ne dépendent pas de l’ordre des offres. Les comparaisons de non-mutation portent sur un instantané des champs, de l’état et du nombre d’entrées d’historique, pas sur le HTML complet.

## Résultats d’exécution

Conditions : Java 21, Maven, profil `test`, H2 en mémoire.

| Commande | Résultat |
|---|---|
| `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" -DskipTests clean test-compile` | `BUILD FAILURE` à la compilation des tests : `OffreService`, `OffreCommand`, `StatutOffre` et les nouveaux accesseurs d’`Offre` n’existent pas encore en production. Les références correspondent aux contrats testés pour l’étape d’implémentation. Aucune exécution US-02 n’a eu lieu. |
| `$env:GIT_CONFIG_COUNT='2'; $env:GIT_CONFIG_KEY_0='core.excludesFile'; $env:GIT_CONFIG_VALUE_0='C:/Users/hp/Desktop/stageflow_approcheB/.gitignore'; $env:GIT_CONFIG_KEY_1='safe.directory'; $env:GIT_CONFIG_VALUE_1='C:/Users/hp/Desktop/stageflow_approcheB'; mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" "-Dtest=AccessScopeServiceTest,AccessScopeIntegrationTest,AccessFlowEndToEndTest,AccessScopeRepositoryAdapterIntegrationTest,RepositorySecretScanTest" surefire:test` | `BUILD SUCCESS`; tests US-01 déjà compilés : 21 réussis, 0 échec, 0 erreur, 0 ignoré. Aucun test US-01 n’a été modifié. |

Lors du premier passage test-first, `test-compile` a échoué car les contrats de production US-02 n’existaient pas encore. Après leur implémentation, la compilation a réussi et les tests US-02 ont été exécutés.

## Exécution après implémentation

| Commande | Résultat |
|---|---|
| `mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" -DskipTests test-compile` | `BUILD SUCCESS`; 30 classes de production et 13 sources de test compilées. |
| Tests ciblés US-02 : `-Dtest=OffreTest,OffreServiceContractTest,OffreWorkflowIntegrationTest,OfferFlowEndToEndTest,OfferArchitectureTest` | `BUILD SUCCESS`; 17 tests réussis, 0 échec, 0 erreur, 0 ignoré. |
| `$env:GIT_CONFIG_COUNT='2'; $env:GIT_CONFIG_KEY_0='core.excludesFile'; $env:GIT_CONFIG_VALUE_0='C:/Users/hp/Desktop/stageflow_approcheB/.gitignore'; $env:GIT_CONFIG_KEY_1='safe.directory'; $env:GIT_CONFIG_VALUE_1='C:/Users/hp/Desktop/stageflow_approcheB'; mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" "-Dtest=OfferLengthValidationEndToEndTest" test` | `BUILD SUCCESS`; 2 tests bout en bout réussis couvrant les trois limites à la création et à la modification. |
| `$env:GIT_CONFIG_COUNT='2'; $env:GIT_CONFIG_KEY_0='core.excludesFile'; $env:GIT_CONFIG_VALUE_0='C:/Users/hp/Desktop/stageflow_approcheB/.gitignore'; $env:GIT_CONFIG_KEY_1='safe.directory'; $env:GIT_CONFIG_VALUE_1='C:/Users/hp/Desktop/stageflow_approcheB'; mvn "-Duser.home=C:\Users\hp" "-Dmaven.repo.local=C:\Users\hp\.m2\repository" clean verify` | `BUILD SUCCESS`; suite complète 40/40, dont les tests US-01 inchangés. Rapports JaCoCo global, US-01 et US-02 générés. |

Couverture JaCoCo de la logique ciblée US-02 (`OffreService`, `Offre`, `OffreDetails`, `StatutOffre`, `HistoriqueStatut`) : **124/131 lignes couvertes (94,66 %)** et **26/34 branches couvertes (76,47 %)**. La couverture lignes dépasse le seuil demandé de 60 %.

## Correction des issues SonarQube signalées

Le groupe a rapporté une analyse manuelle avec Quality Gate **FAILED**, 6 nouvelles issues, 91,5 % de couverture et 0 % de duplications. Les corrections appliquées sont : `OffreDetails` regroupe les cinq valeurs de l’offre afin de ramener le constructeur à quatre paramètres; `OffreController` utilise une constante pour la redirection répétée; les tests US-02 isolent les valeurs préparatoires des lambdas `assertThrows` tout en gardant les mêmes appels vérifiés et assertions.

L’analyse SonarQube a ensuite été relancée manuellement sur le serveur local, projet StageFlow : Quality Gate **PASSED**, **0 nouvelle issue**, couverture du nouveau code **91,6 %**. Le groupe a accepté le résultat et l’exécution finale de 40/40 tests. Aucun fichier de test ni issue US-01 n’a été retouché.

## Fichiers de test US-02

- `src/test/java/ma/stageflow/domain/offer/OffreTest.java`
- `src/test/java/ma/stageflow/application/service/OffreServiceContractTest.java`
- `src/test/java/ma/stageflow/testing/OffreWorkflowIntegrationTest.java`
- `src/test/java/ma/stageflow/testing/OfferArchitectureTest.java`
- `src/test/java/ma/stageflow/testing/OfferFlowEndToEndTest.java`
- `src/test/java/ma/stageflow/testing/OfferLengthValidationEndToEndTest.java` (nouveau test de correction; aucun test existant modifié)

## Fichiers de production US-02

- `src/main/java/ma/stageflow/application/command/OffreCommand.java`
- `src/main/java/ma/stageflow/application/error/TransitionOffreInterditeException.java`
- `src/main/java/ma/stageflow/application/port/OffreWorkflowRepository.java`
- `src/main/java/ma/stageflow/application/service/OffreService.java`
- `src/main/java/ma/stageflow/domain/offer/Offre.java`, `OffreDetails.java` et `StatutOffre.java`
- `src/main/java/ma/stageflow/domain/statushistory/HistoriqueStatut.java`
- `src/main/java/ma/stageflow/persistence/OffreWorkflowRepositoryAdapter.java`
- `src/main/java/ma/stageflow/persistence/repository/OffreRepository.java`
- `src/main/java/ma/stageflow/web/controller/OffreController.java`
- `src/main/java/ma/stageflow/web/form/OffreForm.java`
- `src/main/resources/templates/offres/liste.html`, `offres/formulaire.html`, `erreurs/introuvable.html`

`pom.xml` déclare ArchUnit 1.5.1 en portée `test` et produit le rapport JaCoCo US-02 sous `target/site/jacoco-business-us02/`.
