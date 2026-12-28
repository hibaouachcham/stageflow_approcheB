# Sprint US-03 — Tests

## Matrice de traçabilité

| Critère officiel | Tests correspondants | Vérification observée |
|---|---|---|
| US03-CA01 — publication | `OffreExamenTest#publicationChangesSubmittedOfferToPublishedAndRecordsTransition`; `OffreExamenServiceTest#publicationReusesManagerOfferScopeAndRecordsPublishedTransition`; `OffreExamenIntegrationTest#ca03PublicationPersistsStatusAuthorTimeAndHistory`; `OffreExamenEndToEndTest#ca03ManagerCanPublishSubmittedOfferThroughPostRoute` | Une offre `SOUMISE` est publiée et passe à `PUBLIÉE` via le domaine, le service, la persistance et la vraie route HTTP. |
| US03-CA02 — refus avec motif et retour au brouillon | `OffreExamenTest#rejectionReturnsOfferToDraftAndStoresCurrentAndHistoricalReason`, `draftOfferCannotBeRejectedAndRejectionDoesNotAddHistory`; `OffreExamenServiceTest#nullRefusalReasonIsRejectedWithoutMutation`, `emptyRefusalReasonIsRejectedWithoutMutation`, `whitespaceOnlyRefusalReasonIsRejectedWithoutMutation`, `refusalAcceptsExactlyOneThousandCharacters`, `refusalRejectsOneThousandAndOneCharactersWithoutMutation`; `OffreExamenIntegrationTest#ca02RefusalPersistsReasonAtTheMaximumLength`, `ca02NullRefusalReasonLeavesDatabaseStateUnchanged`, `ca02EmptyRefusalReasonLeavesDatabaseStateUnchanged`, `ca02WhitespaceOnlyRefusalReasonLeavesDatabaseStateUnchanged`, `ca02OneThousandAndOneCharacterRefusalReasonLeavesDatabaseStateUnchanged`; `OffreExamenEndToEndTest#ca02RefusalPostAcceptsExactlyOneThousandCharacters`, `ca02MissingMotifParameterBindsAsNullAndLeavesOfferUnchanged`, `ca02EmptyMotifIsRejectedWithoutChangingOfferOrHistory`, `ca02WhitespaceOnlyMotifIsRejectedWithoutChangingOfferOrHistory`, `ca02OneThousandAndOneCharacterMotifIsRejectedWithoutChangingOfferOrHistory` | Null/absent, vide, espaces et 1 001 caractères sont refusés sans mutation; 1 000 caractères est accepté. Un refus valide ramène l’offre à `BROUILLON`; une offre déjà en brouillon ne peut pas être refusée. |
| US03-CA03 — correction et resoumission | `OffreExamenTest#eachRefusalKeepsItsOwnReasonAfterTutorResubmits`; `OffreExamenIntegrationTest#ca05ResubmissionClearsCurrentReasonAndKeepsEveryHistoricalRefusalReason`; `OffreExamenEndToEndTest#ca05TutorSeesCurrentReasonAndResubmissionKeepsEachHistoricalReason` | Après refus, le tuteur voit le motif dans le brouillon, corrige et resoumet par le parcours HTTP; le motif courant est effacé et chaque motif antérieur reste historisé. |
| US03-CA04 — contrôle de la filière | `OffreExamenServiceTest#foreignManagerCannotPublishAndOfferRemainsUnchanged`, `foreignManagerCannotRefuseAndOfferRemainsUnchanged`; `OffreExamenIntegrationTest#ca04ForeignManagerCannotPublishAndDatabaseStateIsUnchanged`, `ca04ForeignManagerCannotRefuseAndDatabaseStateIsUnchanged`; `OffreExamenEndToEndTest#ca04ForeignManagerCannotPublishAndResponseDoesNotDiscloseOffer`, `ca04ForeignManagerCannotRefuseAndResponseDoesNotDiscloseOffer` | Les tentatives de publication et de refus par un responsable d’une autre filière sont vérifiées séparément. L’état de l’offre et de l’historique reste inchangé et la réponse HTTP ne divulgue pas l’offre. |
| US03-CA05 — historisation des transitions | Publication : `OffreExamenTest#publicationChangesSubmittedOfferToPublishedAndRecordsTransition`; `OffreExamenServiceTest#publicationReusesManagerOfferScopeAndRecordsPublishedTransition`; `OffreExamenIntegrationTest#ca03PublicationPersistsStatusAuthorTimeAndHistory`; `OffreExamenEndToEndTest#ca03ManagerCanPublishSubmittedOfferThroughPostRoute`. Refus et resoumission : `OffreExamenTest#rejectionReturnsOfferToDraftAndStoresCurrentAndHistoricalReason`, `eachRefusalKeepsItsOwnReasonAfterTutorResubmits`; `OffreExamenIntegrationTest#ca02RefusalPersistsReasonAtTheMaximumLength`, `ca05ResubmissionClearsCurrentReasonAndKeepsEveryHistoricalRefusalReason`, `ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear`; `OffreExamenEndToEndTest#ca02RefusalPostAcceptsExactlyOneThousandCharacters`, `ca05TutorSeesCurrentReasonAndResubmissionKeepsEachHistoricalReason` | Le nouveau test d’intégration force `flush()` puis `clear()`, relit l’offre et vérifie les trois événements de soumission, refus et nouvelle soumission : auteur rechargé, date dans l’intervalle du scénario, ordre chronologique, anciens/nouveaux statuts et motif historique. |

Les préfixes `ca01`, `ca03` et `ca05` présents dans certains noms de méthodes reflètent la numérotation historique utilisée lors de la création des tests. Les noms sont conservés exactement; la matrice ci-dessus suit la numérotation officielle de `specification.md`.

## Comportement complémentaire : liste des offres à examiner

Le filtrage de la liste n’est pas numéroté comme critère d’acceptation dans `specification.md`. Il est documenté comme comportement complémentaire : `OffreExamenServiceTest#submittedListUsesAuthenticatedManagersPersistedProgramInRepositoryQuery`; `OffreExamenIntegrationTest#ca01ListIsFilteredInDatabaseByPersistedManagerProgramAndSubmittedStatus`; `OffreExamenEndToEndTest#ca01ManagerListUsesPersistedProgramAndIgnoresClientProgramParameter`. Ces tests vérifient le compte persistant du responsable, le filtrage en base sur sa filière et le statut `SOUMISE`, ainsi que l’ignorance d’un paramètre de filière fourni par le client.

Les quatre classes US-03 totalisent 39 tests dans les rapports Surefire de la suite complète :

| Niveau | Classe | Tests réussis | Résultat |
|---|---|---:|---|
| Unitaire domaine | `OffreExamenTest` | 4/4 | Tous réussis |
| Unitaire service | `OffreExamenServiceTest` | 14/14 | Tous réussis |
| Intégration | `OffreExamenIntegrationTest` | 11/11 | Tous réussis; le test complémentaire relit les événements après `flush()` et `clear()` |
| Bout en bout | `OffreExamenEndToEndTest` | 10/10 | Tous réussis après correction d’injection |
| **Total US-03** |  | **39/39** | **Tous réussis dans la suite complète** |
| **Suite complète** | 15 classes | **79/79** | **0 échec, 0 erreur, 0 ignoré** |

Le total US-03 est la somme des résultats Surefire des quatre classes (4 + 14 + 11 + 10) présents dans cette exécution complète; il ne correspond pas à une commande ciblant les quatre classes séparément.

## Fichiers de test US-03

- `src/test/java/ma/stageflow/domain/offer/OffreExamenTest.java`
- `src/test/java/ma/stageflow/application/service/OffreExamenServiceTest.java`
- `src/test/java/ma/stageflow/testing/OffreExamenIntegrationTest.java`
- `src/test/java/ma/stageflow/testing/OffreExamenEndToEndTest.java`

## Routes et indépendance des vérifications

Les tests E2E utilisent les routes réelles, la session HTTP et un jeton CSRF frais pour chaque POST. Le parcours CA05 soumet l’offre du tuteur par `POST /offres/{id}/soumettre`, puis suit les refus, la consultation du motif dans le brouillon, sa modification et les resoumissions. Les offres des scénarios de limite du motif sont indépendantes; chaque action invalide compare l’état et l’historique avant/après.

Les tests US-01 et US-02 ainsi que leurs helpers n’ont pas été modifiés pour US-03.

## Tests manuels rapportés par l’équipe

L’équipe a communiqué avoir vérifié les espaces `responsable-info`, `etudiant-info` et `tuteur-alpha`, puis le parcours fonctionnel US-03 : soumission par le tuteur, visibilité dans la filière du responsable, publication ou refus avec motif, retour au brouillon, correction et nouvelle soumission. Ces vérifications sont rapportées, pas rejouées pendant la clôture documentaire.

L’historique de l’offre manuelle `c5cf7f91-1119-4a6f-b645-32a81aa90f0f` n’a pas été directement consulté dans la base H2 en cours (`jdbc:h2:mem:stageflow`). Les tests d’intégration utilisent la base H2 de test `jdbc:h2:mem:stageflow_test`.

## Historique d’exécution

| Commande ou étape | Résultat |
|---|---|
| Première exécution de `mvn test-compile`, avant la production US-03 | `BUILD FAILURE` : API de production US-03 absentes; deux erreurs du helper E2E concernaient l’import d’`Authentication` et l’inférence de `List.of(() -> role)`. Les corrections autorisées du helper ont été appliquées avant l’implémentation. |
| `mvn test-compile`, après implémentation et corrections de conformité | `BUILD SUCCESS`; compilation seulement, aucun test exécuté par cette commande. |
| Exécution ciblée historique, avant le test complémentaire | À cette étape, `OffreExamenTest` 4/4, `OffreExamenServiceTest` 9/9 et `OffreExamenIntegrationTest` 10/10 avaient réussi. Les 10 tests E2E avaient d’abord échoué avant leur corps avec une `ParameterResolutionException` sur `OffreService tutorOffers` et `OffreRepository offers`. La commande combinée exacte n’est pas reproduite dans les traces conservées et n’est pas reconstituée ici. |
| `mvn "-Dtest=OffreExamenEndToEndTest" test` — résultat historique | Après ajout de `@Autowired` au constructeur du test, `BUILD SUCCESS`; 10/10 tests E2E réussis. Le total de 33/33 correspond à ce résultat historique et est remplacé par les comptes finaux 39/39 US-03 et 79/79 suite complète consignés ci-dessus. |
| `mvn -o "-Duser.home=C:\Users\pc" "-Dmaven.repo.local=C:\Users\pc\.m2\repository" "-Dtest=OffreExamenIntegrationTest" test` | Après ajout de `ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear`, `BUILD SUCCESS`; 11 tests exécutés, 11 réussis, 0 échec, 0 erreur, 0 ignoré. |
| `mvn -o "-Duser.home=C:\Users\pc" "-Dmaven.repo.local=C:\Users\pc\.m2\repository" test` | Exécution complète finale : `BUILD SUCCESS`; 79 tests exécutés, 79 réussis, 0 échec, 0 erreur, 0 ignoré. Les rapports Surefire répartissent les tests US-03 en 4 + 14 + 11 + 10 = 39. |
| `mvn -o "-Duser.home=C:\Users\pc" "-Dmaven.repo.local=C:\Users\pc\.m2\repository" jacoco:report@report-business-us03` | `BUILD SUCCESS`; le rapport a chargé `target/jacoco.exec` et analysé trois classes. |

## JaCoCo métier US-03

Commande finale : `mvn -o "-Duser.home=C:\Users\pc" "-Dmaven.repo.local=C:\Users\pc\.m2\repository" jacoco:report@report-business-us03` — `BUILD SUCCESS`, trois classes analysées. `target/jacoco.exec` est partagé et peut contenir des exécutions de plusieurs User Stories.

| Classe | Lignes couvertes | Branches couvertes |
|---|---:|---:|
| `OffreExamenService` | 33/38 — 86,84 % | 11/12 — 91,67 % |
| `Offre` | 61/63 — 96,83 % | 13/14 — 92,86 % |
| `HistoriqueStatut` | 17/18 — 94,44 % | Aucune branche |
| **Total** | **111/119 — 93,28 %** | **24/26 — 92,31 %** |

Instructions : **415/445 — 93,26 %**. Rapports HTML et XML sous `target/site/jacoco-business-us03/` (`index.html` et `jacoco.xml`). Le fichier d’exécution partagé peut contenir des données des tests US-02 et US-03; ces taux ne mesurent donc pas exclusivement la contribution des tests US-03.

Lors de la première tentative de génération, Maven n’a pas pu résoudre le parent Spring Boot 3.5.16 parce que l’accès réseau était refusé. La même commande a ensuite réussi avec l’accès réseau autorisé, mais le rapport était vide : les motifs `<include>` ne sélectionnaient aucun fichier `.class`. L’ajout de jokers a ensuite sélectionné quatre classes, dont `OffreDetails`. Après remplacement par les trois chemins exacts terminés par `.class`, une nouvelle tentative standard a de nouveau échoué à résoudre le parent faute d’accès réseau; la relance avec l’accès autorisé a réussi et le rapport final couvre `OffreExamenService`, `Offre` et `HistoriqueStatut` seulement. Ces incidents sont des erreurs de résolution réseau du POM, pas des erreurs de compilation Java.

## État

Les résultats Surefire et JaCoCo finaux sont consignés. L’analyse SonarQube a été signalée comme réussie par l’équipe; le Quality Gate n’a pas été confirmé indépendamment. Les tests manuels ont été rapportés par l’équipe et n’ont pas été rejoués pendant cette clôture. L’historique de l’offre manuelle dans la base H2 `jdbc:h2:mem:stageflow` n’a pas été consulté; le test d’intégration porte sur la base H2 de test. La clôture documentaire de US-03 a été acceptée le 26/12/2026.
