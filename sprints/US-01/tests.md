# Sprint US-01 — Tests

## Suivi des tests

| Test / groupe | Criteres | Tests ecrits | Compiles | Executes | Reussis / echoues |
|---|---|---:|---:|---:|---|
| `AccessScopeServiceTest` (4 tests) | US01-CA03 | Oui | Oui | Non | Non determine |
| `AccessScopeIntegrationTest` (5 tests) | US01-CA02, CA03, CA04 | Oui | Oui | Non | Non determine |
| `AccessFlowEndToEndTest` (4 tests) | US01-CA01, CA02, CA03 | Oui | Oui | Non | Non determine |
| `RepositorySecretScanTest` (2 tests) | US01-CA04 | Oui | Oui | Non | Non determine |

Le total est de 15 tests ecrits et compiles. Aucun test n'a ete execute; aucun resultat de reussite ou d'echec n'est suppose. Compilation realisee avec `mvn -DskipTests test-compile`.

## Matrice de tracabilite

| Critere | Tests correspondants | Verification observable |
|---|---|---|
| US01-CA01 | `AccessFlowEndToEndTest#validLoginUsesCsrfRedirectAndSessionCookie`; `AccessFlowEndToEndTest#invalidCredentialsAndMissingCsrfAreRejected` | Session et page protegee apres connexion valide; redirection vers `/login?error` apres identifiants invalides. |
| US01-CA02 | `AccessScopeIntegrationTest#demonstrationAccountsCoverRolesProgramsAndCompaniesWithoutPlaintextPasswords`; connexions des trois roles dans `AccessFlowEndToEndTest` | Six comptes; roles et rattachements verifies depuis les comptes persistes; connexion etudiant, tuteur et responsable. |
| US01-CA03 | Les 4 tests unitaires; les tests d'integration de perimetre; `AccessFlowEndToEndTest#anonymousAndOutOfScopeRequestsAreRefusedWithoutResourceDisclosure` | Autorisations/refus pour etudiant/candidature, tuteur/offre et candidature, responsable/offre; le client ne transmet que l'identifiant de ressource; refus identique pour ressource absente ou hors perimetre. |
| US01-CA04 | `AccessScopeIntegrationTest#demonstrationAccountsCoverRolesProgramsAndCompaniesWithoutPlaintextPasswords`; les 2 tests de `RepositorySecretScanTest` | Comparaison avec l'encodeur et scan des affectations litterales dans les fichiers suivis ou non ignores; references de configuration et valeurs generees distinguees des valeurs en clair. |

## Fichiers de test

- `src/test/java/ma/stageflow/application/service/AccessScopeServiceTest.java`
- `src/test/java/ma/stageflow/testing/AccessScopeIntegrationTest.java`
- `src/test/java/ma/stageflow/testing/AccessFlowEndToEndTest.java`
- `src/test/java/ma/stageflow/testing/RepositorySecretScanTest.java`
- `src/test/java/ma/stageflow/testing/TestOnlyAccessProbe.java`
- `src/test/java/ma/stageflow/testing/AccessTestConfiguration.java`
- `src/test/resources/application-test.properties`

Le point de controle HTTP est exclusivement sous `src/test/java`; il n'est pas inclus dans l'artefact applicatif.

`AccessTestConfiguration` cree des tables H2 de test pour les offres et candidatures fictives. Les rattachements des comptes sont lus depuis `UserRepository`, donc depuis les comptes applicatifs persistants; ils ne sont pas dupliques dans des tables de test. Le controleur de test transmet seulement l'identifiant de ressource au service.

Le test CSRF charge un jeton frais depuis `/login` apres authentification avant les POST proteges et la deconnexion. Le test de session utilise un second client sans gestionnaire de cookies et verifie son refus sur `/accueil`.

## Décisions et limites architecturales

- `StageFlowUserDetailsService` dépend directement de `UserRepository`. `architecture.md` décrit le sens général Présentation → Application/métier → Accès aux données et attribue à la sécurité l’association de l’acteur à son rôle, sans préciser si ce service de sécurité peut utiliser directement un dépôt. Cette frontière reste à clarifier; aucune refonte n’est engagée dans US-01.
- Les entités du domaine portent des annotations Jakarta Persistence. `architecture.md` retient Spring Data JPA, mais ne précise pas si les entités doivent rester indépendantes des annotations de persistance. Ce couplage est consigné sans modifier le modèle ni le document de référence.
- Les contrôles de périmètre renvoient le même refus applicatif pour une ressource absente ou hors périmètre. Le point de contrôle HTTP de test traduit ces refus en réponse uniforme. Les futurs contrôleurs métier devront conserver un mapping HTTP uniforme sans exposer l’existence d’une ressource.

Les 15 tests sont compilés mais n'ont pas été exécutés. Leurs résultats restent non déterminés. La compilation des sources de test a été effectuée avec `mvn -DskipTests test-compile`.
