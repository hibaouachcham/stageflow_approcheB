# Bilan du Sprint 5 — US-05, candidater à une offre

## État des validations

| Étape | État consigné |
|---|---|
| Plan d’implémentation | Validé après correction du contrat : `candidater(UUID etudiantId, UUID offreId, String lettreMotivation)`. |
| Plan et écriture des tests US-05 | Plan de tests accepté; les quatre classes prévues ont été créées. Les tests ciblés finaux sont acceptés à 19/19. |
| Implémentation US-05 | Acceptée par le groupe. |
| Corrections E2E et couverture du rôle | Plan accepté; correction limitée à `CandidatureEndToEndTest.java` et `CandidatureServiceTest.java`; résultat ciblé 19/19 accepté. |
| Isolation H2 | Plan accepté; deux URL distinctes appliquées aux annotations `@SpringBootTest` US-05; aucune configuration globale modifiée. |
| Vérification complète Maven et JaCoCo | Acceptée : `mvn clean verify`, 127/127 tests réussis et couverture rapportée. |
| SonarQube | Résultat communiqué et accepté : Quality Gate Passed, couverture du nouveau code 96,5 %, duplications 0 %, nouveaux problèmes 0, Security Hotspots 0. |
| Tests manuels | Le groupe rapporte que tous les scénarios prévus ont réussi. |
| Livrables de clôture | Préparés selon le plan validé; attente de l’examen et de l’acceptation documentaire explicite. |

## Objectif et règles retenues

US-05 permet à un étudiant de candidater à une offre admissible avec une lettre de motivation. Le contrôleur transmet au service l’UUID de l’étudiant authentifié; le service reçoit le contrat `candidater(UUID etudiantId, UUID offreId, String lettreMotivation)` et porte les vérifications métier.

- L’offre doit être publiée et correspondre à la filière de l’étudiant.
- L’utilisateur persistant doit exister et avoir le rôle `ETUDIANT`.
- Une candidature par couple étudiant/offre est garantie par le contrôle métier et par une contrainte d’unicité en base.
- Les tests vérifient le refus d’une lettre `null` et d’une lettre composée d’espaces/tabulations; la chaîne vide `""` n’est pas explicitement testée. Aucune longueur maximale n’est définie.
- Les statuts actifs pour le plafond sont `soumise`, `en étude` et `retenue`; les statuts non actifs sont `refusée` et `retirée`. Le plafond est de cinq candidatures actives.
- Le workflow de l’acceptation définitive reste hors du périmètre US-05 et est traité séparément dans US-07.

## Critères d’acceptation

Les quatre critères US05-CA01 à US05-CA04 sont couverts par les tests unitaires, d’intégration H2, E2E et d’architecture décrits dans [tests.md](tests.md). Les résultats finaux ciblés et complets sont réussis. Les scénarios manuels sont déclarés réussis par le groupe; leur détail n’a pas été communiqué.

## Résultats techniques

### Maven et tests

- `mvn clean verify` : **BUILD SUCCESS**.
- Compilation : 40 sources de production et 25 sources de test compilées.
- Projet : 127 tests exécutés, 127 réussis, 0 échec, 0 erreur, 0 ignoré.
- US-05 : 19 tests exécutés, 19 réussis, 0 échec, 0 erreur, 0 ignoré.
- Répartition US-05 : service 7/7, intégration 5/5, E2E 4/4, architecture 3/3.
- Rapports Surefire : `target/surefire-reports/`.

La première suite complète avait échoué avec trois erreurs d’intégration, car les tests E2E et d’intégration partageaient une base H2 mémoire conservée par `DB_CLOSE_DELAY=-1`. L’isolation par URL H2 propre à chaque classe a corrigé le problème. Le résultat final est celui de la vérification exécutée après cette correction.

### JaCoCo

| Périmètre | Lignes couvertes | Branches couvertes |
|---|---:|---:|
| Global | 576/629 — **91,57 %** | 153/198 — **77,27 %** |
| `CandidatureService` | 21/22 — **95,45 %** | 17/20 — **85 %** |
| `Candidature` | 15/15 — **100 %** | aucune branche mesurée |
| `CandidatureWorkflowRepositoryAdapter` | 11/11 — **100 %** | aucune branche mesurée |
| `StatutCandidature` | 6/6 — **100 %** | aucune branche mesurée |

Rapport HTML : `target/site/jacoco/index.html`. Rapport XML : `target/site/jacoco/jacoco.xml`. Fichier d’exécution : `target/jacoco.exec`. Les taux des classes US-05 proviennent du rapport global; aucun rapport dédié n’est configuré dans le POM.

### SonarQube

Résultat rapporté par le groupe et accepté :

- Quality Gate : **Passed**.
- Couverture du nouveau code : **96,5 %** (exigence indiquée : au moins 80 %).
- Duplications : **0 %** (exigence indiquée : au plus 3 %).
- Nouveaux problèmes : **0**; Security Hotspots : **0**.
- 13 fichiers analysés : 9 fichiers de production et 4 fichiers de test.
- Avertissements conservés : `sonar.java.libraries` vide et `Missing blame information for 13 files`. Ils ont été expliqués; aucun fichier n’a été modifié pour les corriger.

Ces résultats sont rapportés tels que communiqués par le groupe; l’analyse n’a pas été relancée pendant la clôture documentaire.

## Durée et périmètre modifié

La durée réellement consacrée au Sprint 5 est déclarée par le groupe à **2 heures**, pour un maximum autorisé de 3 heures.

La présente clôture documentaire crée `sprints/US-05/tests.md`, `sprints/US-05/bilan.md` et `sprints/US-05/AIlog.md`, et complète `validations.md`. Elle ne modifie aucune source, aucun test, `pom.xml` ni aucun autre dossier de sprint. Aucun commit ou push n’est effectué.

## État de clôture

Les éléments techniques et le résultat SonarQube sont acceptés selon les validations du groupe. Les livrables de clôture attendent maintenant l’examen documentaire explicite; le sprint n’est pas marqué terminé dans ce bilan avant cette acceptation.

