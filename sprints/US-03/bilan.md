# Bilan du Sprint 3 — US-03 (accepté le 26/12/2026)

## Objectif

Réaliser US-03 : permettre au responsable d’examiner les offres soumises de sa filière en les publiant ou en les refusant avec un motif, puis permettre au tuteur de corriger et de resoumettre une offre refusée.

## Travail réalisé

- Liste des offres `SOUMISES` filtrée en base selon la filière retrouvée depuis le compte persistant du responsable authentifié.
- Contrôle des actions individuelles de publication et de refus par filière, avec réutilisation de `AccessScopeService.requireManagerOffer`.
- Publication d’une offre soumise et historique de la transition.
- Refus avec motif obligatoire, limité à 1 000 caractères; un motif nul, vide, composé d’espaces ou de 1 001 caractères est refusé.
- Affichage du motif courant au tuteur dans ses offres brouillon. À la resoumission, le motif courant est effacé et les motifs de refus restent conservés dans les entrées d’historique correspondantes.
- Ajout de quatre classes de tests US-03 sans modification des tests ou helpers des Sprints 1 et 2.

## Critères d’acceptation

| Critère | État constaté | Preuve consignée |
|---|---|---|
| US03-CA01 | Vérifié par les tests ciblés | Une offre `SOUMISE` de la filière du responsable passe à `PUBLIÉE`; les tests de publication sont listés sous ce critère même si deux noms de méthode portent historiquement le préfixe `ca03`. |
| US03-CA02 | Vérifié par les tests ciblés | Le refus exige un motif valide et ramène l’offre à `BROUILLON`. Les cas absent, nul, vide, espaces, 1 000 et 1 001 caractères sont couverts. |
| US03-CA03 | Vérifié par les tests ciblés | Après refus, le tuteur voit le motif dans le brouillon, corrige et resoumet; le motif courant est effacé et chaque motif reste dans son historique. Les méthodes de parcours portent historiquement le préfixe `ca05`. |
| US03-CA04 | Vérifié par les tests ciblés | Publication et refus d’une offre d’une autre filière testés séparément, avec absence de mutation et de divulgation HTTP. |
| US03-CA05 | Vérifié par les tests domaine et d’intégration | Le test `ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear` force l’écriture, vide le contexte JPA, relit l’offre depuis la base de test et vérifie les trois événements de soumission, refus et nouvelle soumission : auteurs rechargés, dates dans l’intervalle du scénario et ordonnées, anciens/nouveaux statuts et motifs. Le test de publication existant vérifie aussi son événement. |

## Tests et couverture

Les rapports Surefire finaux de la suite complète confirment **79/79 tests réussis**, 0 échec, 0 erreur et 0 ignoré. Les quatre classes US-03 comptent `OffreExamenTest` 4/4, `OffreExamenServiceTest` 14/14, `OffreExamenIntegrationTest` 11/11 et `OffreExamenEndToEndTest` 10/10, soit **39 tests US-03** dans cette exécution. Le test d’intégration ajouté relit les trois transitions après `EntityManager.flush()` puis `EntityManager.clear()`. Les erreurs d’injection E2E des exécutions antérieures restent dans l’historique; l’exécution finale de la classe E2E a réussi 10/10.

Le rapport JaCoCo final couvre trois classes : **415/445 instructions (93,26 %)**, **111/119 lignes (93,28 %)** et **24/26 branches (92,31 %)**. Le fichier `target/jacoco.exec` est partagé et peut agréger des exécutions de plusieurs User Stories; ces pourcentages ne sont pas attribuables exclusivement aux tests US-03. Les détails figurent dans `tests.md`.

## Fichiers US-03 concernés

Production créée :

- `src/main/java/ma/stageflow/application/service/OffreExamenService.java`
- `src/main/java/ma/stageflow/web/controller/ResponsableOffreController.java`
- `src/main/resources/templates/responsable/offres.html`

Production modifiée :

- `pom.xml`
- `src/main/java/ma/stageflow/application/port/OffreWorkflowRepository.java`
- `src/main/java/ma/stageflow/domain/offer/Offre.java`
- `src/main/java/ma/stageflow/domain/statushistory/HistoriqueStatut.java`
- `src/main/java/ma/stageflow/persistence/OffreWorkflowRepositoryAdapter.java`
- `src/main/java/ma/stageflow/persistence/repository/OffreRepository.java`
- `src/main/resources/templates/accueil.html`
- `src/main/resources/templates/offres/liste.html`

Tests créés :

- `src/test/java/ma/stageflow/domain/offer/OffreExamenTest.java`
- `src/test/java/ma/stageflow/application/service/OffreExamenServiceTest.java`
- `src/test/java/ma/stageflow/testing/OffreExamenIntegrationTest.java`
- `src/test/java/ma/stageflow/testing/OffreExamenEndToEndTest.java`

Les tests existants des Sprints 1 et 2 n’ont pas été modifiés pour US-03.

## Vérifications manuelles

Selon les résultats communiqués par l’équipe, le parcours manuel a couvert la visibilité des offres soumises selon la filière, la publication, le refus avec motif obligatoire, le retour au brouillon, la correction et la nouvelle soumission. Ces essais ne sont pas rejoués dans le cadre de cette mise à jour documentaire. L’historique réel de l’offre manuelle `c5cf7f91-1119-4a6f-b645-32a81aa90f0f` n’a pas été consulté dans la base H2 de l’application (`jdbc:h2:mem:stageflow`). Le test d’intégration vérifie la base H2 de test distincte.

## Analyse SonarQube et limites restantes

L’équipe a communiqué que l’analyse SonarQube US-03 avait réussi. Les métadonnées locales identifient le projet `StageFlow` sur SonarQube 10.6, mais aucun résultat indépendant du Quality Gate n’est disponible; le Gate n’est donc pas déclaré confirmé. L’analyse n’a pas été relancée pour cette clôture.

L’audit a également relevé que le lien **Modifier** reste affiché dans la liste du tuteur pour les offres non `BROUILLON`, alors que le métier refuse leur modification. Cette anomalie d’interface est conservée comme point à traiter; aucun code n’a été modifié ici.

`mvn clean verify` n’a pas été exécuté pendant cette clôture. La commande complète `mvn ... test` a réussi avec 79 tests et le rapport JaCoCo US-03 a été régénéré. Aucune durée active fiable n’a été mesurée.

## Durée estimée

Durée estimée : environ 3 heures de réalisation et de travail actif. Il s’agit d’une estimation déclarative, et non d’un chronométrage continu.

## État

Bilan actualisé et accepté par le groupe le 26/12/2026.
