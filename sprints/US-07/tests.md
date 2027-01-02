# Tests US-07 — Acceptation des tests écrits

## Décision

Le groupe a accepté les 21 tests US-07 le 2027-01-01. Ils couvrent US07-CA01 à US07-CA06. Au moment de cette acceptation de l’écriture, aucune exécution n’était encore consignée.

## Fichiers et couverture

| Type | Fichier | Scénarios | Critères principaux |
|---|---|---:|---|
| Unitaire domaine | `CandidatureAcceptationDomainTest.java` | 4 | CA01, CA02, CA03, CA06 |
| Unitaire domaine | `OffreAcceptationDomainTest.java` | 2 | CA04, CA06 |
| Unitaire service | `CandidatureAcceptationServiceTest.java` | 6 | CA01 à CA05 |
| Intégration H2 | `CandidatureAcceptationIntegrationTest.java` | 4 | CA01 à CA06, persistance et rollback |
| Intégration concurrence H2 | `CandidatureAcceptationConcurrencyIntegrationTest.java` | 1 | CA02, CA04 |
| Bout en bout HTTP | `CandidatureAcceptationEndToEndTest.java` | 4 | CA01 à CA06, rôle et CSRF |

Les fixtures utilisent les statuts actifs `SOUMISE`, `EN_ETUDE` et `RETENUE`. Les statuts `REFUSEE` et `RETIREE` ne sont pas retirés automatiquement. L’acceptation conserve `RETENUE` et positionne `posteAttribue`.

## Résultat initial d’exécution

Commande tentée lors de l’écriture des tests :

```text
mvn "-Dtest=CandidatureAcceptationDomainTest,OffreAcceptationDomainTest,CandidatureAcceptationServiceTest,CandidatureAcceptationIntegrationTest,CandidatureAcceptationConcurrencyIntegrationTest,CandidatureAcceptationEndToEndTest" test
```

Maven s’est arrêté avant la compilation pendant la résolution de `org.springframework.boot:spring-boot-starter-parent:3.5.16`. L’accès à Maven Central a échoué avec `Permission denied: getsockopt`. Aucun scénario n’a été exécuté; aucun résultat de réussite n’est affirmé pour cette tentative.

Les exécutions ci-dessous ont ensuite réussi. La suite globale inclut également les tests US-05 et US-06.

## Exécution ciblée après implémentation

Commande :

```text
mvn "-Dtest=CandidatureAcceptationServiceTest,CandidatureAcceptationIntegrationTest,CandidatureAcceptationConcurrencyIntegrationTest,CandidatureAcceptationEndToEndTest" test
```

Résultat : BUILD SUCCESS; 15 tests exécutés, 15 réussis, 0 échec, 0 erreur, 0 ignoré.

| Classe | Réussis / exécutés |
|---|---:|
| `CandidatureAcceptationServiceTest` | 6/6 |
| `CandidatureAcceptationIntegrationTest` | 4/4 |
| `CandidatureAcceptationConcurrencyIntegrationTest` | 1/1 |
| `CandidatureAcceptationEndToEndTest` | 4/4 |

Le test de concurrence a réussi avec H2. Ce résultat ne valide pas le comportement des verrous sur une base de données réelle. Cette exécution ciblée ne comprend pas les six tests des deux classes domaine US-07.

## Validation globale

Commande : `mvn clean verify`

Résultat : BUILD SUCCESS; 163 tests exécutés, 163 réussis, 0 échec, 0 erreur, 0 ignoré. La compilation a réussi pour 49 fichiers de production et 35 fichiers de test.

| User Story | Résultat |
|---|---:|
| US-05 | 16/16 |
| US-06 | 15/15 |
| US-07 | 21/21 |

Les 21 tests US-07 se répartissent ainsi : `CandidatureAcceptationServiceTest` 6/6; `CandidatureAcceptationDomainTest` 4/4; `OffreAcceptationDomainTest` 2/2; `CandidatureAcceptationIntegrationTest` 4/4; `CandidatureAcceptationConcurrencyIntegrationTest` 1/1; `CandidatureAcceptationEndToEndTest` 4/4. Le test de concurrence a réussi sous H2; aucune conclusion n’est tirée sur le comportement des verrous avec une base de données réelle.

Durée Maven rapportée pour `mvn clean verify` : 48,494 secondes. Cette durée concerne la commande Maven; elle ne représente pas la durée du sprint.

### Couverture JaCoCo globale

| Mesure | Couvert / total | Pourcentage |
|---|---:|---:|
| Instructions | 3 403 / 3 754 | 90,65 % |
| Lignes | 762 / 834 | 91,37 % |
| Branches | 224 / 298 | 75,17 % |

Rapports globaux générés sous `target/site/jacoco/` : `index.html` et `jacoco.xml`.

Le rapport dédié US-04 a été ignoré car `target/jacoco-us04.exec` était absent. Le rapport JaCoCo global a été généré et `mvn clean verify` a réussi; l’absence du fichier US-04 n’est pas un échec global.

### Analyse SonarQube

Résultat communiqué et confirmé par le groupe pour le projet `StageFlow-US07` : **ANALYSIS SUCCESSFUL**, avec **Quality Gate PASSED**.

L’analyse portait sur 13 fichiers source et 6 fichiers de test configurés dans le périmètre US-07. Certains fichiers source sont des composants partagés inclus comme dépendances. Le rapport JaCoCo importé était le rapport global du projet, `target/site/jacoco/jacoco.xml`.

Les résultats SonarQube et les pourcentages JaCoCo globaux indiqués ci-dessus sont distincts.
