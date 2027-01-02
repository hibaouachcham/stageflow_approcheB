# Bilan du Sprint 7 — US-07, accepter une candidature retenue et attribuer un poste

## État des validations

| Étape | État consigné |
|---|---|
| Plan d’implémentation | Validé avec les précisions consignées sur `posteAttribue`, les statuts actifs, l’ordre des verrous et le plafond maximal de trois heures. |
| Plan et écriture des tests | 21 tests écrits et acceptés; aucun résultat de réussite n’était consigné au moment de cette acceptation. |
| Implémentation | Implémentation présente; aucune acceptation formelle distincte n’est consignée. |
| Exécution ciblée | Acceptée : 15/15 tests sur quatre classes. |
| Vérification complète et JaCoCo | Acceptées : `mvn clean verify`, 163/163; résultats JaCoCo globaux consignés ci-dessous. |
| SonarQube | Résultat communiqué et confirmé : `StageFlow-US07`, `ANALYSIS SUCCESSFUL`, `Quality Gate PASSED`. |
| Livrables de clôture | Proposés pour examen; en attente d’acceptation explicite. |

## Objectif et règles retenues

US-07 permet à un étudiant d’accepter une candidature qui lui appartient et qui est retenue. L’acceptation attribue un poste, retire les autres candidatures actives de l’étudiant et fait passer l’offre à `POURVUE` lorsque tous ses postes sont attribués.

L’attribution est représentée par `posteAttribue`; la candidature retenue conserve son statut. Les statuts actifs retirés automatiquement sont `SOUMISE`, `EN_ETUDE` et `RETENUE`.

## Critères d’acceptation

| Critère | Résultat constaté dans les tests |
|---|---|
| US07-CA01 | L’acceptation d’une candidature retenue appartenant à l’étudiant est vérifiée. |
| US07-CA02 | L’attribution d’un poste, le refus d’une seconde attribution et l’absence de poste disponible sont couverts. |
| US07-CA03 | Les autres candidatures actives sont retirées; les statuts terminaux ne sont pas modifiés. |
| US07-CA04 | L’offre reste publiée tant qu’un poste reste disponible et devient pourvue au dernier poste. Le scénario de concurrence a réussi avec H2. |
| US07-CA05 | Le refus d’une candidature d’un autre étudiant ou qui n’est pas retenue est vérifié, sans mutation. Les scénarios HTTP couvrent aussi le rôle et le CSRF. |
| US07-CA06 | Les changements de statut de candidature et d’offre sont vérifiés avec leur auteur, leur date, et les statuts ancien et nouveau. |

## Tests et résultats

Lors de l’écriture des tests, une première tentative Maven s’est arrêtée avant la compilation pendant la résolution de `org.springframework.boot:spring-boot-starter-parent:3.5.16` depuis Maven Central. Aucun scénario n’a été exécuté lors de cette tentative.

Après l’implémentation, la suite ciblée de quatre classes a réussi à 15/15 : service 6/6, intégration 4/4, concurrence H2 1/1 et bout en bout 4/4. Cette commande ciblée ne comprenait pas les six tests des deux classes de domaine.

`mvn clean verify` : **BUILD SUCCESS**, 163 tests exécutés, 163 réussis, 0 échec, 0 erreur et 0 ignoré. Répartition relevée : US-05 16/16, US-06 15/15 et US-07 21/21. La durée Maven rapportée est de 48,494 secondes.

## JaCoCo global

| Mesure | Couvert / total | Pourcentage |
|---|---:|---:|
| Instructions | 3 403 / 3 754 | 90,65 % |
| Lignes | 762 / 834 | 91,37 % |
| Branches | 224 / 298 | 75,17 % |

Ces valeurs viennent du rapport global `target/site/jacoco/`; elles ne sont pas attribuées exclusivement à US-07. Le rapport dédié US-04 a été ignoré faute de `target/jacoco-us04.exec`. Cela n’a pas empêché la génération du rapport global ni la réussite de `mvn clean verify`.

## SonarQube

Le résultat communiqué et confirmé pour le projet `StageFlow-US07` est **ANALYSIS SUCCESSFUL**, avec **Quality Gate PASSED**.

L’analyse portait sur **13 fichiers source et 6 fichiers de test** configurés pour le périmètre US-07. Certains fichiers source sont des composants partagés, notamment des éléments d’`AccessScope`, des entités, des repositories et la configuration de sécurité. Le rapport JaCoCo importé était global au projet, depuis `target/site/jacoco/jacoco.xml`.

Aucune métrique SonarQube supplémentaire n’est rapportée ici.

## Fichiers concernés par US-07

Production et configuration :

- `pom.xml`
- `src/main/java/ma/stageflow/application/port/CandidatureAcceptationRepository.java`
- `src/main/java/ma/stageflow/application/service/CandidatureAcceptationService.java`
- `src/main/java/ma/stageflow/domain/candidature/Candidature.java`
- `src/main/java/ma/stageflow/domain/offer/Offre.java`
- `src/main/java/ma/stageflow/persistence/CandidatureAcceptationRepositoryAdapter.java`
- `src/main/java/ma/stageflow/persistence/repository/CandidatureRepository.java`
- `src/main/java/ma/stageflow/persistence/repository/OffreRepository.java`
- `src/main/java/ma/stageflow/persistence/repository/UserRepository.java`
- `src/main/java/ma/stageflow/security/SecurityConfiguration.java`
- `src/main/java/ma/stageflow/web/controller/EtudiantCandidatureController.java`
- `src/main/resources/templates/accueil.html`
- `src/main/resources/templates/etudiant/candidatures.html`

Tests :

- `src/test/java/ma/stageflow/domain/candidature/CandidatureAcceptationDomainTest.java`
- `src/test/java/ma/stageflow/domain/offer/OffreAcceptationDomainTest.java`
- `src/test/java/ma/stageflow/application/service/CandidatureAcceptationServiceTest.java`
- `src/test/java/ma/stageflow/testing/CandidatureAcceptationIntegrationTest.java`
- `src/test/java/ma/stageflow/testing/CandidatureAcceptationConcurrencyIntegrationTest.java`
- `src/test/java/ma/stageflow/testing/CandidatureAcceptationEndToEndTest.java`

Le périmètre SonarQube comprend 13 fichiers source; il inclut des composants partagés et ne correspond donc pas uniquement à la liste des fichiers de production créés ou modifiés pour US-07.

## Limites

Le test de concurrence a réussi avec H2; il ne valide pas le comportement des verrous sur une base de données réelle. La coordination avec une soumission US-05 simultanée n’est pas établie par les tests disponibles.

L’estimation proposée de la durée totale est de **3 heures de travail actif**, à confirmer par le groupe. Ce n’est pas une durée réelle confirmée ni un chronométrage. Elle est distincte du plafond maximal de trois heures prévu dans le plan. La durée Maven rapportée de 48,494 secondes concerne uniquement `mvn clean verify`.

Aucune modification de `besoin.md` n’est effectuée.

## État de clôture

Le bilan, le journal IA, `tests.md` et la mise à jour de `validations.md` ont été acceptés par le groupe le 2027-01-01. Cette acceptation concerne uniquement la clôture documentaire; l’implémentation ne sera pas déclarée formellement acceptée sans validation explicite du groupe.
