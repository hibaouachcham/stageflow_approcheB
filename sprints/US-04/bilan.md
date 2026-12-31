# Bilan du sprint US-04 — consulter et rechercher les offres publiées

## État des validations

| Élément | État consigné |
|---|---|
| Plan d’implémentation | Validé avec les précisions de sécurité, d’identité et de filtrage. |
| Plan et écriture des tests initiaux | Plan validé; 19 tests écrits dans les trois premiers fichiers avant l’implémentation, puis exécutés après celle-ci. L’écriture a été acceptée. Quatre tests d’intégration wildcard ont ensuite été ajoutés et acceptés dans un quatrième fichier; les résultats d’exécution restent consignés séparément ci-dessous. |
| Implémentation fonctionnelle | Acceptée. |
| Correction de l’échappement SQL | Acceptée; quatre tests H2 ajoutés, puis passés dans la relance à 23/23. |
| Première exécution ciblée | Historique conservé : 22 réussis et un échec d’assertion CA03. |
| Correction de l’assertion CA03 et relance | Acceptées; résultat final ciblé 23/23. |
| Compte rendu SonarQube | Accepté avec le statut **BLOQUÉ**; analyse non exécutée. |
| Clôture documentaire précédente | Acceptée par le groupe dans la conversation avant la reprise complémentaire. |
| Reprise CA03 — exécution séparée | Les deux tests de lieu seul ont réussi séparément en 2/2; résultat accepté. |
| Reprise CA03 — suite ciblée complète | Les deux tests CA03 ont ensuite été inclus dans l’exécution des quatre classes US-04; résultat accepté à 25/25. |
| Test E2E CA02 — état vide | `ca02NoMatchingKeywordShowsEmptyState` ajouté; il vérifie la réponse 200, l’absence de l’offre et le message français du template. Il a réussi dans la dernière exécution ciblée 26/26. |
| Régression globale du projet | 103/104 réussis, un échec hors US-04; `BUILD FAILURE`. Résultat conservé distinctement de l’exécution ciblée. |
| Rapport JaCoCo métier US-04 initial | Rapport généré et résultats acceptés; périmètre historique limité à deux classes (35/39 lignes, 89,74 %; 16/16 branches, 100 %). |
| Rapport JaCoCo métier US-04 étendu | Résultats acceptés; quatre classes analysées, 64/68 lignes (94,12 %) et 16/16 branches (100 %). |
| Exécution complémentaire `OffreRechercheWildcardIntegrationTest` | Résultat communiqué par le groupe le 31/12/2026 : 7/7, 0 échec, 0 erreur, 0 ignoré; `BUILD SUCCESS`, durée 56,728 s. Cette exécution limitée à une classe n’est pas une nouvelle validation de la suite complète US-04; aucune acceptation distincte n’est consignée. |
| Actualisation documentaire des quatre livrables | Acceptée explicitement par le groupe. |

## Objectif et travail réalisé

US-04 permet à un étudiant de consulter les offres publiées de sa filière et de les filtrer par mot-clé et par lieu.

- La route `/etudiant/offres` est réservée à `ETUDIANT` dans `SecurityConfiguration`.
- `OffreEtudiantController` transmet l’`Authentication` et les filtres au service. `OffreConsultationService` vérifie le compte, le rôle et la filière persistée de l’étudiant; la filière n’est pas choisie à partir d’une valeur navigateur.
- Le port `OffreWorkflowRepository` transmet le périmètre et les filtres à l’adaptateur. `OffreRepository` filtre en persistance par filière et statut `PUBLIEE`, recherche le mot-clé dans le titre **ou** la description, et applique le lieu comme filtre séparé. Les valeurs de filtre sont normalisées; les recherches sont insensibles à la casse et partielles.
- L’adaptateur échappe `!`, `%` et `_` comme littéraux; les trois expressions JPQL `LIKE` utilisent `ESCAPE '!'`.
- Aucun ajout de dépendance n’est consigné.

## Critères d’acceptation

| Critère | État et preuve |
|---|---|
| **US04-CA01** — offres publiées ciblant la filière de l’étudiant | Vérifié par les tests unitaires, intégration et E2E déjà exécutés et acceptés. Les tests portent sur la filière issue du compte étudiant et les offres `PUBLIEE`. |
| **US04-CA02** — recherche par mot-clé | Vérifié par les tests exécutés : correspondance dans le titre seul **ou** la description seule, exclusion sans correspondance, casse et sous-chaîne. Les quatre tests H2 de jokers passaient dans la relance 23/23. `ca02NoMatchingKeywordShowsEmptyState` vérifie également l’état vide; il a réussi dans l’exécution ciblée finale 26/26. |
| **US04-CA03** — recherche par lieu | Le filtre combiné au mot-clé et le lieu seul sont vérifiés. Les deux tests complémentaires ont d’abord réussi séparément en 2/2, puis dans l’exécution ciblée 25/25, et enfin dans la dernière exécution 26/26. |
| **US04-CA04** — exclusion des offres non publiées et d’autres filières | Vérifié par les scénarios d’exclusion, les contrôles de rôle et d’authentification, et les assertions des deux tests de lieu seul; leur exécution finale est incluse dans le résultat ciblé 26/26. |

## Fichiers concernés

### Production créée

- `src/main/java/ma/stageflow/application/service/OffreConsultationService.java`
- `src/main/java/ma/stageflow/web/controller/OffreEtudiantController.java`
- `src/main/resources/templates/etudiant/offres.html`

### Production modifiée

- `src/main/java/ma/stageflow/application/port/OffreWorkflowRepository.java`
- `src/main/java/ma/stageflow/persistence/OffreWorkflowRepositoryAdapter.java`
- `src/main/java/ma/stageflow/persistence/repository/OffreRepository.java`
- `src/main/java/ma/stageflow/security/SecurityConfiguration.java`

### Configuration de build modifiée

- `pom.xml` — ajout de l’exécution de rapport JaCoCo `report-business-us04`, sans ajout de dépendance.

### Tests créés ou complétés

- `src/test/java/ma/stageflow/application/service/OffreConsultationServiceTest.java`
- `src/test/java/ma/stageflow/testing/OffreConsultationIntegrationTest.java` — ajout de `ca03LocationOnlyFilterMatchesSubstringAndExcludesOtherLocations`, réussi séparément en 2/2 avec le test E2E complémentaire, puis dans les exécutions ciblées 25/25 et 26/26.
- `src/test/java/ma/stageflow/testing/OffreConsultationEndToEndTest.java` — correction CA03 antérieure et ajouts de `ca03LocationOnlyFilterReturnsMatchingPublishedOffersOnly` et `ca02NoMatchingKeywordShowsEmptyState`; les méthodes CA03 et le test d’état vide ont réussi dans la dernière exécution ciblée 26/26. Le statut HTTP est vérifié avec `assertEquals(200, response.statusCode())`.
- `src/test/java/ma/stageflow/testing/OffreRechercheWildcardIntegrationTest.java`

## Tests et corrections

Commande des deux exécutions ciblées :

```text
mvn "-Dmaven.repo.local=target/maven-repository" "-Dtest=OffreConsultationServiceTest,OffreConsultationIntegrationTest,OffreConsultationEndToEndTest,OffreRechercheWildcardIntegrationTest" test
```

La première exécution a compilé production et tests, puis obtenu **22 réussis, 1 échec, 0 erreur et 0 ignoré**. L’échec était `OffreConsultationEndToEndTest#ca03LocationFilterMatchesSubstringAndCombinesWithKeyword`; les offres `matching` et `otherLocation` partageaient le même titre. Après validation du plan, leurs titres ont été rendus distincts et les assertions ont vérifié l’inclusion et les exclusions séparément. Aucun code de production n’a été modifié pour cette correction.

La relance ciblée historique a produit `BUILD SUCCESS` :

| Classe | Réussis | Échecs | Erreurs | Ignorés |
|---|---:|---:|---:|---:|
| `OffreConsultationServiceTest` | 12 | 0 | 0 | 0 |
| `OffreConsultationIntegrationTest` | 3 | 0 | 0 | 0 |
| `OffreConsultationEndToEndTest` | 4 | 0 | 0 | 0 |
| `OffreRechercheWildcardIntegrationTest` | 4 | 0 | 0 | 0 |
| **Total exécuté et accepté** | **23** | **0** | **0** | **0** |

Les quatre tests H2 wildcard vérifient les cas positifs et négatifs pour `%`, `_` et `!`. Les deux nouveaux tests de lieu seul ont été ajoutés après le résultat historique de 23/23; leur exécution ultérieure figure dans la section suivante.

Avant l’exécution ciblée des quatre classes, les deux tests complémentaires de lieu seul ont été exécutés séparément : **2/2 réussis**, 0 échec, 0 erreur et 0 ignoré (`BUILD SUCCESS`), durée Maven 1 min. Cette exécution distincte ne constitue pas le résultat final 25/25.

### Exécutions postérieures et rapport JaCoCo

La suite complète du projet a ensuite été exécutée avec `mvn "-Dmaven.repo.local=target/maven-repository" test` : **104 tests**, 103 réussis, 1 échec, 0 erreur et 0 ignoré; `BUILD FAILURE`. L’échec hors US-04 est `OffreExamenIntegrationTest#ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear`, ligne 221, sur l’assertion de l’intervalle attendu de la date d’événement. Aucun code ni test n’a été modifié pour cette vérification. Durée Maven : 1 min 45 s.

En exécution distincte, les quatre classes US-04 ont réussi **25/25**, 0 échec, 0 erreur et 0 ignoré (`BUILD SUCCESS`) : `OffreConsultationServiceTest` 12/12, `OffreConsultationIntegrationTest` 4/4, `OffreConsultationEndToEndTest` 5/5 et `OffreRechercheWildcardIntegrationTest` 4/4. L’agent a écrit dans `target/jacoco-us04.exec` avec `append=false`. Durée Maven : 1 min 29 s. Ce résultat concerne uniquement les quatre classes US-04 et ne transforme pas l’échec de la suite complète en réussite.

Après l’ajout de `ca02NoMatchingKeywordShowsEmptyState`, la dernière exécution ciblée a utilisé la commande suivante :

```text
mvn "-Dmaven.repo.local=target/maven-repository" "-Djacoco.destFile=target/jacoco-us04.exec" "-Djacoco.append=false" "-Dtest=OffreConsultationServiceTest,OffreConsultationIntegrationTest,OffreConsultationEndToEndTest,OffreRechercheWildcardIntegrationTest" test
```

Elle a terminé avec `BUILD SUCCESS` : **26 tests exécutés, 26 réussis, 0 échec, 0 erreur, 0 ignoré**. La répartition est `OffreConsultationServiceTest` 12/12, `OffreConsultationIntegrationTest` 4/4, `OffreConsultationEndToEndTest` 6/6 et `OffreRechercheWildcardIntegrationTest` 4/4. Durée Maven : 1 min 03 s. Les rapports Surefire courants correspondent à cette exécution; les rapports historiques 12/3/4/4 ont été remplacés.

Le 31/12/2026, le groupe a ensuite communiqué l’exécution complémentaire d’une seule classe :

```text
mvn "-Dtest=OffreRechercheWildcardIntegrationTest" test
```

Résultat communiqué : **7 tests exécutés, 7 réussis, 0 échec, 0 erreur, 0 ignoré**, `BUILD SUCCESS`; durée Maven : 56,728 s. Cette exécution vérifie la classe wildcard après l’ajout des scénarios sur la description et des trois témoins négatifs `M_%T`, `M!X%T` et `M!_XT`. Elle ne constitue pas une nouvelle exécution des quatre classes ciblées ni de la suite complète du projet. Le résultat est consigné comme communiqué par le groupe, sans lui attribuer d’acceptation distincte.

La commande réellement exécutée pour produire le rapport dédié est :

```text
mvn "-Dmaven.repo.local=target/maven-repository" jacoco:report@report-business-us04
```

Elle a terminé avec `BUILD SUCCESS`, en 2,341 s, et a chargé `target/jacoco-us04.exec`. L’effective POM indique Surefire 3.5.6 sans surcharge de `forkCount` ni `reuseForks`; les valeurs par défaut appliquées sont `forkCount=1` et `reuseForks=true`.

## JaCoCo et SonarQube

### JaCoCo

Le rapport métier US-04 initial a chargé `target/jacoco-us04.exec` et analysé uniquement `OffreConsultationService` et `OffreWorkflowRepositoryAdapter`. Il a produit `target/site/jacoco-business-us04/index.html` et `target/site/jacoco-business-us04/jacoco.xml`; ses résultats à deux classes restent historiques.

| Classe incluse | Lignes couvertes | Branches couvertes |
|---|---:|---:|
| `OffreConsultationService` | 19/19 | 14/14 |
| `OffreWorkflowRepositoryAdapter` | 16/20 | 2/2 |
| **Total du rapport métier US-04** | **35/39 — 89,74 %** | **16/16 — 100 %** |

Les taux historiques de **89,74 % des lignes** et **100 % des branches** portent uniquement sur ces deux classes, et non sur l’ensemble du projet. La durée consignée pour la génération initiale est 3,612 s.

Après validation de l’élargissement du périmètre, le rapport courant inclut également `OffreEtudiantController` et `SecurityConfiguration`. Il porte uniquement sur ces quatre classes de production retenues pour US-04 :

| Classe incluse | Lignes couvertes | Branches couvertes |
|---|---:|---:|
| `OffreConsultationService` | 19/19 — 100 % | 14/14 — 100 % |
| `OffreWorkflowRepositoryAdapter` | 16/20 — 80 % | 2/2 — 100 % |
| `OffreEtudiantController` | 7/7 — 100 % | aucune branche mesurée |
| `SecurityConfiguration` | 22/22 — 100 % | aucune branche mesurée |
| **Total du périmètre JaCoCo US-04** | **64/68 — 94,12 %** | **16/16 — 100 %** |

Les seules lignes non couvertes de ce rapport sont les lignes 44 (`findAllFilieres`), 54 (`findOffersByCompanyId`) et 59–60 (`findSubmittedOffersByProgramId`) de `OffreWorkflowRepositoryAdapter`. Elles appartiennent à des méthodes historiques hors du parcours étudiant US-04; aucune exclusion ni aucun test artificiel n’a été ajouté pour augmenter le taux. Le rapport HTML est `target/site/jacoco-business-us04/index.html`; le rapport XML est `target/site/jacoco-business-us04/jacoco.xml`.

### SonarQube — **BLOQUÉ**

Aucune analyse SonarQube n’a été exécutée. Lors du précontrôle antérieur, le scanner était installé, mais aucun serveur accessible ni paramètre projet exploitable n’avait été établi. Lors du précontrôle le plus récent, l’XML JaCoCo dédié existait et n’était pas vide, et `http://localhost:9000` répondait HTTP 200; toutefois, `SONAR_TOKEN` n’était pas disponible dans l’environnement. Le prérequis d’authentification n’étant pas satisfait, aucune commande d’analyse n’a été lancée et aucun résultat SonarQube n’est disponible. Le statut demeure **BLOQUÉ**.

| Indicateur | Résultat |
|---|---|
| Bugs | Non disponible — analyse non exécutée |
| Vulnérabilités | Non disponible — analyse non exécutée |
| Security Hotspots | Non disponible — analyse non exécutée |
| Code smells | Non disponible — analyse non exécutée |
| Couverture | Non disponible dans SonarQube — aucune analyse exécutée; le rapport JaCoCo local dédié couvre quatre classes US-04 |
| Duplications | Non disponible — analyse non exécutée |
| Quality Gate | Non disponible — aucune analyse soumise |

Il est impossible de distinguer d’éventuelles issues préexistantes de celles introduites par US-04 sans analyse. Aucun résultat nul n’est supposé.

## Durée et limites

- Première exécution Maven ciblée : 1 min 13 s.
- Relance ciblée : 55,682 s.
- Cumul mesuré de ces deux commandes : 2 min 8,682 s (environ 2 min 9 s).
- Suite complète postérieure : 1 min 45 s; exécution ciblée US-04 à 25/25 : 1 min 29 s; génération du rapport JaCoCo : 3,612 s; génération de l’effective POM : 1 min 54 s.
- Dernière exécution ciblée US-04 à 26/26 : 1 min 03 s; génération du rapport JaCoCo étendu à quatre classes : 2,341 s.
- Exécution complémentaire d’`OffreRechercheWildcardIntegrationTest` seule, rapportée le 31/12/2026 : 56,728 s.
- Durée des étapes antérieures aux exécutions : **non consignée**.
- Durée totale du sprint : **non déterminable**; le respect de la limite globale de trois heures ne peut pas être vérifié précisément. Les durées nouvellement mesurées ne permettent pas de reconstruire le temps antérieur.
- Durée des travaux documentaires et de la reprise CA03 : non mesurée dans les traces.
- SonarQube reste BLOQUÉ; aucune analyse n’a été exécutée. Aucun travail de correction de l’échec global hors US-04 n’a été entrepris dans cette reprise.

## Acceptation antérieure et reprise actuelle

Le groupe avait accepté la clôture documentaire précédente de US-04 après l’acceptation séparée de l’implémentation, du résultat ciblé 23/23 et du compte rendu SonarQube **BLOQUÉ**. Cette acceptation antérieure est conservée comme historique.

La reprise CA03 a ajouté les deux tests de lieu seul, d’abord exécutés séparément à 2/2, puis inclus dans l’exécution ciblée 25/25. La reprise de couverture a ensuite ajouté `ca02NoMatchingKeywordShowsEmptyState`; la dernière exécution complète ciblée des quatre classes reste 26/26. L’exécution plus récente du 31/12/2026 concerne uniquement `OffreRechercheWildcardIntegrationTest` : 7/7 selon le résultat communiqué par le groupe, sans acceptation distincte consignée. Le rapport JaCoCo étendu couvre quatre classes, 64/68 lignes (94,12 %) et 16/16 branches (100 %). La suite complète distincte reste en `BUILD FAILURE` à 103/104 en raison d’un échec hors US-04. SonarQube demeure **BLOQUÉ**; aucune analyse n’a été exécutée faute de `SONAR_TOKEN` au dernier précontrôle. La clôture documentaire antérieure et cette actualisation des quatre livrables sont acceptées par le groupe.
