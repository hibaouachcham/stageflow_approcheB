# Sprint US-05 — Tests

## Périmètre

Les tests couvrent US05-CA01 à US05-CA04. Les quatre classes ci-dessous constituent la suite ciblée US-05; leur résultat final accepté est de 19 tests réussis sur 19, sans échec, erreur ni test ignoré.

| Classe | Couche | Nombre final | Critères couverts |
|---|---|---:|---|
| `CandidatureServiceTest` | Unitaire | 7 | CA01 à CA04 : lettre absente/vide, rôle étudiant, offre admissible, doublon et plafond de candidatures actives |
| `CandidatureWorkflowIntegrationTest` | Intégration H2 | 5 | CA01 à CA04 : persistance de la lettre et du statut, unicité étudiant/offre, offre publiée et de la filière, décompte des statuts actifs |
| `CandidatureEndToEndTest` | Bout en bout | 4 | CA01 à CA04 : candidature soumise, refus du doublon, passage de quatre à cinq candidatures actives et refus de la sixième; le scénario de lettre blanche vérifie un message contenant « lettre » ou « motivation », sans garantir à lui seul la langue française |
| `CandidatureArchitectureTest` | Architecture | 3 | Respect des dépendances et des frontières hexagonales prévues pour US-05 |
| **Total** |  | **19** |  |

## Règles métier vérifiées

- Les tests vérifient le refus d’une lettre `null` et d’une lettre composée d’espaces/tabulations; la chaîne vide `""` n’est pas explicitement testée. L’intégration vérifie qu’aucune candidature n’est persistée dans ces cas. L’E2E vérifie que la réponse contient « lettre » ou « motivation », ce qui ne garantit pas à lui seul la langue française. Aucune longueur maximale n’est appliquée.
- La candidature est créée pour l’identifiant étudiant transmis au service et pour une offre publiée correspondant à la filière de l’étudiant.
- Un utilisateur existant dont le rôle n’est pas `ETUDIANT` est refusé et aucune sauvegarde n’est demandée.
- Le doublon étudiant/offre est refusé par le contrôle métier et protégé par l’unicité en base sur le couple étudiant/offre.
- Le plafond compte exactement les statuts actifs `soumise`, `en étude` et `retenue`. `refusée` et `retirée` ne sont pas comptées. Le cinquième dépôt est autorisé et le sixième refusé.
- Les tests d’architecture vérifient les règles de dépendance retenues dans l’architecture hexagonale.

## Historique des exécutions

| Étape | Résultat |
|---|---|
| Première tentative d’exécution des tests écrits avant la production | Échec de compilation car les types et opérations métier nécessaires n’existaient pas encore; aucun test fonctionnel exécuté. Cette limitation a été levée après l’implémentation. |
| Première exécution ciblée après implémentation | 18 tests : 16 réussis, 1 échec et 1 erreur. L’E2E CA03 parcourait une relation JPA différée hors session; l’E2E CA04 héritait de données créées par une autre méthode. |
| Corrections autorisées | Assertion CA03 fondée sur les UUID/comptage; nettoyage des candidatures E2E avant chaque méthode; test unitaire de refus d’un rôle non étudiant et vérification qu’aucune sauvegarde n’est demandée. Les objectifs et les assertions des scénarios ont été conservés. |
| Exécution ciblée après ces corrections | 19/19 réussis. |
| Première vérification complète `mvn clean verify` | 124/127 réussis et 3 erreurs d’intégration, dues au partage de la base H2 en mémoire entre les tests E2E et d’intégration. |
| Correction d’isolation H2 autorisée | URL H2 distinctes portées par les deux annotations `@SpringBootTest` US-05 : `stageflow_candidature_e2e` pour l’E2E et `stageflow_candidature_integration` pour l’intégration. Aucune configuration globale modifiée. |
| Vérification complète finale `mvn clean verify` | `BUILD SUCCESS`; 127/127 tests réussis, 0 échec, 0 erreur, 0 ignoré. Les quatre classes US-05 comptent 7 + 5 + 4 + 3 = 19 tests réussis. |

## Commandes et rapports

- Suite ciblée : exécution Maven des quatre classes `CandidatureServiceTest`, `CandidatureWorkflowIntegrationTest`, `CandidatureEndToEndTest` et `CandidatureArchitectureTest`; résultat final 19/19.
- Vérification complète : `mvn clean verify`; compilation de 40 sources de production et 25 sources de test, puis 127/127 tests réussis.
- Rapports Surefire : `target/surefire-reports/`.
- Rapports JaCoCo globaux : `target/site/jacoco/index.html`, `target/site/jacoco/jacoco.xml`; fichier d’exécution `target/jacoco.exec`.

## Couverture JaCoCo

| Périmètre | Lignes | Branches |
|---|---:|---:|
| Projet entier | 576/629 — 91,57 % | 153/198 — 77,27 % |
| `CandidatureService` | 21/22 — 95,45 % | 17/20 — 85 % |
| `Candidature` | 15/15 — 100 % | aucune branche mesurée |
| `CandidatureWorkflowRepositoryAdapter` | 11/11 — 100 % | aucune branche mesurée |
| `StatutCandidature` | 6/6 — 100 % | aucune branche mesurée |

Les couvertures des classes sont relevées dans le rapport global JaCoCo; le POM ne définit pas de rapport JaCoCo dédié à US-05.

## SonarQube et tests manuels

Le groupe a communiqué et accepté le résultat SonarQube : Quality Gate **Passed**, couverture du nouveau code 96,5 %, duplications 0 %, nouveaux problèmes 0 et Security Hotspots 0. Treize fichiers ont été analysés (9 production, 4 tests). Deux avertissements ont été signalés et expliqués : `sonar.java.libraries` vide, pouvant réduire la précision, et absence d’informations blame pour 13 fichiers avec modifications locales ou non suivis. Aucun fichier n’a été modifié pour ces avertissements et aucun commit n’a été effectué.

Le groupe rapporte que les scénarios manuels prévus pour US-05 ont tous réussi. Le détail des manipulations et leurs dates n’étant pas fourni, aucune étape ni preuve supplémentaire n’est inventée ici.

