# SonarQube — US-06

## Première analyse manuelle communiquée par le groupe

- Serveur : `http://localhost:9000`
- Projet : `StageFlow`
- Résultat du Quality Gate : **FAILED**
- Nouvelles issues : **13**
- Couverture : **76,9 %**, sous le seuil exigé de **80 %**
- Duplications : **0 %**
- Security Hotspots : **0**

## Issues signalées

1. `TuteurCandidatureController` : le littéral `tuteur/candidature-introuvable` est répété; le remplacer par une constante.
2. `CandidatureTraitementEndToEndTest` : assertion du statut HTTP à exprimer avec `assertEquals`.
3. `CandidatureTraitementIntegrationTest` : deux assertions de non-nullité à exprimer avec `assertNotNull`.
4. `CandidatureTraitementIntegrationTest` : neuf lambdas contiennent plus d’un appel pouvant lever une exception; isoler l’appel traité dans chacune sans modifier les vérifications ni supprimer de cas.

## Plan de reprise accepté

- Remplacer le littéral répété par une constante.
- Reformuler les assertions et restructurer les lambdas signalées en conservant leur comportement.
- Ajouter `CandidatureTraitementDomainServiceTest` pour couvrir les transitions du domaine et leur historique, le refus d’une transition par le service et une candidature introuvable.
- Ne modifier ni le POM ni les tests des sprints précédents.
- Relancer les tests US-06 et `mvn clean verify`; le groupe relancera lui-même SonarQube.

Le résultat de la première analyse est conservé tel que communiqué par le groupe. Une nouvelle analyse n’a pas encore été exécutée.

## Vérifications après la reprise

- Le littéral répété a été remplacé par une constante.
- Les assertions indiquées et neuf lambdas d’intégration ont été réécrites sans suppression de vérification ni de cas.
- `CandidatureTraitementDomainServiceTest` a été ajouté pour les transitions et l’historique du domaine, le refus du service et une candidature introuvable.
- Tests US-06 ciblés, nouveau fichier inclus : 15/15 réussis.
- `mvn clean verify` : 141/142 réussis; un test préexistant hors US-06 échoue sur une borne temporelle d’historique dans `OffreExamenIntegrationTest.ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear`. Le test n’a pas été modifié. La cause probable est une différence de précision entre l’horodatage et sa persistance H2; elle reste à confirmer.
- Le groupe n’a pas encore relancé SonarQube. Aucun résultat après reprise n’est affirmé.

## Résultats après correction de précision des historiques

Les dates des historiques d’offre et de candidature sont normalisées à la microseconde avant persistance.

- Test d’offre qui échouait : 1/1 réussi.
- Tests US-06 et nouveau test domaine/service : 15/15 réussis.
- Suite complète `mvn clean verify` : 142/142 réussis.
- JaCoCo des quatre classes spécifiques au traitement US-06 : 77/90 lignes (85,56 %); 15/25 branches (60 %). Le rapport complet est `target/site/jacoco/jacoco.xml`.
- SonarQube n’a pas été relancé; le groupe exécutera l’analyse manuellement. Le premier résultat FAILED et ses 13 nouvelles issues restent consignés ci-dessus jusqu’à réception du nouveau résultat.

## Analyse intermédiaire et correction de la ligne 127

Lors d’une analyse intermédiaire, le groupe a rapporté deux issues affichées :

- une issue US-06 dans `CandidatureTraitementEndToEndTest`, ligne 127, sur l’assertion du statut HTTP pour le POST sans jeton CSRF;
- une issue préexistante sur `/login` dans `SecurityConfiguration`, située hors du nouveau code.

La reprise validée a remplacé `assertTrue(missingCsrf.statusCode() == 403)` par `assertEquals(403, missingCsrf.statusCode())`, sans changer la vérification ni supprimer de cas. Le test ciblé concerné a réussi **1/1**. Cette étape précède le résultat final ci-dessous.

## Nouvelle analyse manuelle communiquée par le groupe

- Serveur : `http://localhost:9000`
- Projet : `StageFlow`
- Quality Gate : **PASSED**
- Nouvelles issues : **0**
- Couverture : **82,6 % sur 132 nouvelles lignes** (seuil exigé : 80 %)
- Duplications : **0 %**
- Security Hotspots : **0**

Résultat fourni par le groupe après reprise. Il remplace le FAILED initial comme dernier résultat SonarQube; l’historique du premier passage demeure consigné plus haut. L’analyse a été lancée par le groupe, pas par l’agent.
