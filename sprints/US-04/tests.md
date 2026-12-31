# Sprint US-04 — Tests

## Périmètre et données

Les tests couvrent les critères US04-CA01 à US04-CA04. L’intégration et l’E2E construisent les offres avec les services d’offre existants; l’E2E se connecte avec un compte étudiant de démonstration et utilise la route réelle. Les contrôles d’intégration identifient les offres par UUID; les contrôles HTML utilisent des titres distincts. Les nouveaux scénarios CA03 de lieu seul utilisent `keyword == null` ou omettent entièrement le paramètre HTTP `motCle`.

## Matrice de traçabilité

| Critère | Tests unitaires | Intégration H2 | End-to-End | Vérification |
|---|---|---|---|---|
| **US04-CA01** — offres publiées de la filière de l’étudiant | `OffreConsultationServiceTest#ca01UsesProgramFromAuthenticatedStudentsPersistedAccount`; `OffreConsultationServiceTest#ca01DoesNotUseClientSuppliedProgramAsStudentScope` | `OffreConsultationIntegrationTest#ca01AndCa04OnlyPublishedOffersForAuthenticatedStudentsProgramAreReturned` | `OffreConsultationEndToEndTest#ca01AndCa04StudentSeesOnlyPublishedOffersForOwnProgramEvenWithForeignProgramParameter` | Le service transmet la filière chargée depuis le compte persistant. L’intégration et la route ne retournent pas les offres d’une autre filière ou non publiées; l’E2E transmet aussi des paramètres de filière étrangers au périmètre étudiant. |
| **US04-CA02** — filtre par mot-clé | `OffreConsultationServiceTest#ca02TrimsAndPassesKeywordForTitleOrDescriptionSearch`; `OffreConsultationServiceTest#ca02IgnoresNullEmptyAndWhitespaceOnlyKeyword` | `OffreConsultationIntegrationTest#ca02KeywordMatchesTitleOrDescriptionAndExcludesNeitherMatch` | `OffreConsultationEndToEndTest#ca02KeywordFindsTitleOrDescriptionCaseInsensitivelyBySubstring`; `OffreConsultationEndToEndTest#ca02NoMatchingKeywordShowsEmptyState` | Le mot-clé est normalisé; les fixtures couvrent titre seul, description seule et aucun des deux, en sous-chaîne et sans dépendre de la casse. Le test d’état vide vérifie aussi l’offre absente et le message français affiché. Les tests wildcard ci-dessous vérifient les métacaractères littéraux dans le mot-clé. |
| **US04-CA03** — filtre par lieu | `OffreConsultationServiceTest#ca03TrimsAndPassesLocationFilter`; `OffreConsultationServiceTest#ca03IgnoresNullEmptyAndWhitespaceOnlyLocation` | `OffreConsultationIntegrationTest#ca03LocationFilterIsCaseInsensitiveSubstringAndCombinesWithKeyword`; `OffreConsultationIntegrationTest#ca03LocationOnlyFilterMatchesSubstringAndExcludesOtherLocations` | `OffreConsultationEndToEndTest#ca03LocationFilterMatchesSubstringAndCombinesWithKeyword`; `OffreConsultationEndToEndTest#ca03LocationOnlyFilterReturnsMatchingPublishedOffersOnly` | Les tests couvrent le lieu combiné au mot-clé et le lieu seul. Les tests de lieu seul vérifient la sous-chaîne `CASA` dans « Casablanca centre », l’exclusion de « Rabat centre » et l’exclusion d’offres d’une autre filière ou non publiées. Ils ont d’abord réussi séparément en 2/2, puis figuraient dans l’exécution ciblée historique 25/25 et dans l’exécution ciblée finale 26/26. |
| **US04-CA04** — exclusion des offres non publiées et d’autres filières | `OffreConsultationServiceTest#ca04RejectsMissingOrUnauthenticatedActorBeforeLoadingAccount` (acteur nul, non authentifié ou sans nom); `OffreConsultationServiceTest#ca04RejectsPersistedAccountWithDifferentRole`; `OffreConsultationServiceTest#ca04RejectsMissingStudentAccount`; `OffreConsultationServiceTest#ca04RejectsStudentWithoutProgram` | `OffreConsultationIntegrationTest#ca01AndCa04OnlyPublishedOffersForAuthenticatedStudentsProgramAreReturned`; assertions d’exclusion de filière et de statut dans `OffreConsultationIntegrationTest#ca03LocationOnlyFilterMatchesSubstringAndExcludesOtherLocations` | `OffreConsultationEndToEndTest#ca01AndCa04StudentSeesOnlyPublishedOffersForOwnProgramEvenWithForeignProgramParameter`; `OffreConsultationEndToEndTest#ca04AnonymousAndNonStudentCannotOpenStudentPage`; assertions d’exclusion dans `OffreConsultationEndToEndTest#ca03LocationOnlyFilterReturnsMatchingPublishedOffersOnly` | La sécurité bloque l’accès anonyme et les rôles non étudiants. Le service vérifie le compte et son rôle. Les résultats sont filtrés selon le compte étudiant et le statut publié; les deux nouveaux scénarios de lieu seul ont été exécutés et réussis. |

Le test unitaire paramétré de `ca04RejectsMissingOrUnauthenticatedActorBeforeLoadingAccount` comprend trois variantes, ce qui contribue au compte Surefire de 12 tests unitaires.

## Recherche littérale des caractères spéciaux

`OffreRechercheWildcardIntegrationTest` utilise H2 et vérifie les correspondances positives et négatives dans la requête JPQL :

| Méthode | Cas vérifié |
|---|---|
| `keywordFilterMatchesLikeCharactersLiterallyAndExcludesWildcardMatches` — paramétré, 3 cas | `%`, `_` et `!_%` dans le titre; les témoins `M_%T`, `M!X%T` et `M!_XT` vérifient les correspondances dues à des échappements incorrects. |
| `descriptionFilterMatchesLikeCharactersLiterallyAndExcludesWildcardMatches` — paramétré, 3 cas | `%`, `_` et `!_%` dans la description seule, avec les mêmes trois témoins négatifs pour le cas combiné. |
| `percentUnderscoreAndEscapeCharacterAreLiteralInLocationFilterToo` — 1 cas | Recherche par lieu littérale de `!_%` et exclusion des trois témoins négatifs. |

La classe représente donc 7 invocations paramétrées/test au total (3 + 3 + 1) dans son exécution dédiée du 31/12/2026.

## Historique d’exécution

Les trois premiers fichiers ont reçu 19 tests écrits avant l’implémentation : 12 tests unitaires, 3 tests d’intégration et 4 tests End-to-End. Leurs assertions n’ont pas été exécutées à ce stade parce que le service et le port nécessaires n’existaient pas encore. Après l’implémentation, quatre tests d’intégration wildcard ont été ajoutés dans un quatrième fichier. Les deux exécutions ciblées historiques portaient donc sur 23 tests (12 + 3 + 4 + 4) : 22/23, puis 23/23 après correction de l’assertion CA03.

```text
mvn "-Dmaven.repo.local=target/maven-repository" "-Dtest=OffreConsultationServiceTest,OffreConsultationIntegrationTest,OffreConsultationEndToEndTest,OffreRechercheWildcardIntegrationTest" test
```

| Exécution | Compilation | Résultat des tests | Durée consignée |
|---|---|---|---:|
| Première exécution après implémentation | Production et tests compilés | 22 réussis, 1 échec, 0 erreur, 0 ignoré. L’échec était `OffreConsultationEndToEndTest#ca03LocationFilterMatchesSubstringAndCombinesWithKeyword`; les deux offres avaient le même titre. | 1 min 13 s |
| Après correction validée de la fixture et des assertions CA03 | Production à jour; compilation des tests réussie | 23 réussis, 0 échec, 0 erreur, 0 ignoré; `BUILD SUCCESS`. | 55,682 s |

Le changement CA03 qui a corrigé l’échec a donné des titres distincts et vérifié séparément l’offre incluse et les deux offres exclues. Aucun code de production n’a été modifié pour ce résultat. La répartition Surefire de cette exécution historique 23/23 était :

- `OffreConsultationServiceTest` — 12/12;
- `OffreConsultationIntegrationTest` — 3/3;
- `OffreConsultationEndToEndTest` — 4/4;
- `OffreRechercheWildcardIntegrationTest` — 4/4.

## Exécution séparée des deux tests CA03 de lieu seul

Après l’ajout et l’acceptation du diff des deux tests CA03, ils ont été exécutés séparément : `OffreConsultationIntegrationTest#ca03LocationOnlyFilterMatchesSubstringAndExcludesOtherLocations` et `OffreConsultationEndToEndTest#ca03LocationOnlyFilterReturnsMatchingPublishedOffersOnly`. Résultat : 2/2 réussis, 0 échec, 0 erreur, 0 ignoré; `BUILD SUCCESS`. Durée Maven : 1 min. JaCoCo `prepare-agent` a été exécuté dans le cycle, sans rapport HTML/XML produit.

## Rapports Surefire courants et reprise ciblée US-04

Les rapports Surefire actuellement disponibles correspondent à la dernière exécution ciblée des quatre classes US-04 : 12 + 4 + 6 + 4 = 26 tests, tous réussis. Les rapports historiques de la relance 23/23 (12/3/4/4) et de la reprise ciblée 25/25 ont été remplacés et ne sont plus les rapports courants; leurs résultats restent consignés. La suite complète du projet a été exécutée séparément et a échoué à 103/104, avec un échec hors US-04.

Les rapports Surefire courants sont :

- `target/surefire-reports/ma.stageflow.application.service.OffreConsultationServiceTest.txt` — 12/12;
- `target/surefire-reports/ma.stageflow.testing.OffreConsultationIntegrationTest.txt` — 4/4;
- `target/surefire-reports/ma.stageflow.testing.OffreConsultationEndToEndTest.txt` — 6/6, dont `ca02NoMatchingKeywordShowsEmptyState`;
- `target/surefire-reports/ma.stageflow.testing.OffreRechercheWildcardIntegrationTest.txt` — 4/4.

## Régression globale et reprise ciblée US-04

| Commande | Résultat |
|---|---|
| `mvn "-Dmaven.repo.local=target/maven-repository" test` | `BUILD FAILURE`; 104 tests exécutés, 103 réussis, 1 échec, 0 erreur, 0 ignoré. Échec hors US-04 : `OffreExamenIntegrationTest#ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear`, ligne 221; assertion sur l’intervalle attendu de la date d’événement. Aucun code ni test n’a été modifié pour cette vérification. Durée Maven : 1 min 45 s. |
| `mvn "-Dmaven.repo.local=target/maven-repository" "-Djacoco.destFile=target/jacoco-us04.exec" "-Djacoco.append=false" "-Dtest=OffreConsultationServiceTest,OffreConsultationIntegrationTest,OffreConsultationEndToEndTest,OffreRechercheWildcardIntegrationTest" test` | `BUILD SUCCESS`; 25 tests exécutés, 25 réussis, 0 échec, 0 erreur, 0 ignoré. `OffreConsultationServiceTest` 12/12; `OffreConsultationIntegrationTest` 4/4; `OffreConsultationEndToEndTest` 5/5; `OffreRechercheWildcardIntegrationTest` 4/4. Durée Maven : 1 min 29 s. |
| `mvn "-Dmaven.repo.local=target/maven-repository" "-Djacoco.destFile=target/jacoco-us04.exec" "-Djacoco.append=false" "-Dtest=OffreConsultationServiceTest,OffreConsultationIntegrationTest,OffreConsultationEndToEndTest,OffreRechercheWildcardIntegrationTest" test` — dernière exécution après ajout du test CA02 d’état vide | `BUILD SUCCESS`; 26 tests exécutés, 26 réussis, 0 échec, 0 erreur, 0 ignoré. `OffreConsultationServiceTest` 12/12; `OffreConsultationIntegrationTest` 4/4; `OffreConsultationEndToEndTest` 6/6; `OffreRechercheWildcardIntegrationTest` 4/4. Durée Maven : 1 min 03 s. |
| `mvn "-Dtest=OffreRechercheWildcardIntegrationTest" test` — exécution complémentaire rapportée le 31/12/2026, limitée à une classe | `BUILD SUCCESS`; 7 tests exécutés, 7 réussis, 0 échec, 0 erreur, 0 ignoré. Résultat communiqué par le groupe; aucune acceptation distincte n’est consignée. Durée Maven : 56,728 s. Cette exécution n’est pas une nouvelle exécution des quatre classes US-04. |

Le résultat 26/26 reste celui de la dernière exécution complète ciblée des quatre classes US-04. L’exécution ultérieure du 31/12/2026 concerne seulement `OffreRechercheWildcardIntegrationTest` et donne 7/7. Les rapports Surefire des classes unitaires, d’intégration et E2E restent rattachés à la précédente exécution 26/26; le rapport wildcard correspond à l’exécution séparée 7/7. Ces rapports proviennent de deux exécutions différentes et ne doivent pas être additionnés comme une nouvelle suite commune.

L’effective POM indique Surefire 3.5.6 sans surcharge de `forkCount` ni `reuseForks`; les valeurs par défaut appliquées sont `forkCount=1` et `reuseForks=true`. La sortie de `prepare-agent` confirme `target/jacoco-us04.exec` avec `append=false` pour les exécutions ciblées à couverture dédiée.

## JaCoCo et SonarQube

Le rapport métier US-04 initial, conservé comme résultat historique, a été généré avec `BUILD SUCCESS` en chargeant `target/jacoco-us04.exec` et en analysant deux classes. Le rapport étendu courant conserve ce fichier d’exécution et les mêmes chemins de sortie. La commande exécutée pour le rapport étendu est :

```text
mvn "-Dmaven.repo.local=target/maven-repository" jacoco:report@report-business-us04
```

Rapports courants : `target/site/jacoco-business-us04/index.html` et `target/site/jacoco-business-us04/jacoco.xml`. Durée Maven du rapport étendu : 2,341 s.

| Classe incluse | Lignes couvertes | Branches couvertes |
|---|---:|---:|
| `OffreConsultationService` | 19/19 | 14/14 |
| `OffreWorkflowRepositoryAdapter` | 16/20 | 2/2 |
| **Total du rapport JaCoCo historique à deux classes** | **35/39 — 89,74 %** | **16/16 — 100 %** |

Le premier rapport couvrait uniquement les deux classes ci-dessus; son résultat 35/39 (89,74 %) reste historique. Le rapport étendu couvre les quatre classes US-04 :

| Classe incluse | Lignes couvertes | Branches couvertes |
|---|---:|---:|
| `OffreConsultationService` | 19/19 — 100 % | 14/14 — 100 % |
| `OffreWorkflowRepositoryAdapter` | 16/20 — 80 % | 2/2 — 100 % |
| `OffreEtudiantController` | 7/7 — 100 % | aucune branche mesurée |
| `SecurityConfiguration` | 22/22 — 100 % | aucune branche mesurée |
| **Total du périmètre US-04** | **64/68 — 94,12 %** | **16/16 — 100 %** |

Les quatre lignes non couvertes sont dans `OffreWorkflowRepositoryAdapter.java` : ligne 44 (`findAllFilieres`), ligne 54 (`findOffersByCompanyId`) et lignes 59–60 (`findSubmittedOffersByProgramId`). Ces méthodes historiques sont hors du parcours étudiant US-04; aucun test n’a été ajouté pour les couvrir artificiellement.

Le chemin XML dédié est `target/site/jacoco-business-us04/jacoco.xml`; le rapport HTML est `target/site/jacoco-business-us04/index.html`. Le chemin XML reste distinct du chemin global par défaut du POM. SonarQube n’a pas été lancé. Au dernier précontrôle, l’XML existait et n’était pas vide, l’endpoint local répondait HTTP 200, mais `SONAR_TOKEN` n’était pas disponible; le statut demeure **BLOQUÉ**. La propriété par défaut du POM pointe toujours vers le rapport JaCoCo global. Pour une future analyse avec couverture US-04, l’import du XML dédié et `sonar.coverage.inclusions` sur les quatre fichiers US-04 devront être passés explicitement à l’analyse, sans limiter l’analyse qualité du reste du projet.
