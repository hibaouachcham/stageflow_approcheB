# StageFlow Lite — US-01

StageFlow Lite est une application web de gestion des stages. Le Sprint 1 implémente US-01 : connexion, session authentifiée et contrôles d’accès côté serveur selon le rôle et les rattachements persistés.

## Fonctionnalités disponibles

- Connexion par identifiant et mot de passe.
- Accueil protégé affichant l’identifiant et le rôle de la session.
- Déconnexion avec invalidation de la session.
- Contrôles de périmètre étudiant/candidature, tuteur/offre, tuteur/candidature et responsable/offre, exercés par les tests automatisés.

L’application ne fournit pas encore de pages métier dédiées aux étudiants, tuteurs ou responsables. Les contrôles de périmètre sont vérifiés par les tests; il n’existe pas de parcours de navigation manuel permettant de tester ces ressources.

## Technologies et prérequis

- Java 21; l’environnement inspecté utilisait Java 21.0.11.
- Maven 3.9.11 constaté dans l’environnement inspecté. Maven 3.10.3 figure dans un ancien registre de validation, mais cette version n’est pas imposée par le `pom.xml`.
- Spring Boot 3.5.16.
- Spring Security, Spring Data JPA, Thymeleaf et H2 : versions gérées par le BOM Spring Boot, sans version indépendante fixée dans le `pom.xml`.
- JaCoCo 0.8.16 pour les rapports de couverture.

Vérifier les versions locales dans Windows PowerShell :

```powershell
java -version
mvn -version
```

## Configurer les mots de passe de démonstration

Le profil `demo` est le profil Spring par défaut. L’initialiseur de démonstration exige les six variables ci-dessous. Si l’une d’elles est absente ou vide, le démarrage échoue en indiquant le nom de la variable manquante.

Les invites PowerShell suivantes demandent les valeurs sans les afficher. Les variables sont définies uniquement pour le processus PowerShell courant; elles ne sont pas enregistrées dans le dépôt ni dans le profil Windows. Choisir un mot de passe personnel pour chacune des six invites.

```powershell
$passwordVariables = @(
    'STAGEFLOW_DEMO_ETUDIANT_INFO_PASSWORD',
    'STAGEFLOW_DEMO_ETUDIANT_RESEAUX_PASSWORD',
    'STAGEFLOW_DEMO_RESPONSABLE_INFO_PASSWORD',
    'STAGEFLOW_DEMO_RESPONSABLE_RESEAUX_PASSWORD',
    'STAGEFLOW_DEMO_TUTEUR_ALPHA_PASSWORD',
    'STAGEFLOW_DEMO_TUTEUR_BETA_PASSWORD'
)

foreach ($name in $passwordVariables) {
    $secureValue = Read-Host "Mot de passe pour $name" -AsSecureString
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureValue)
    try {
        $envValue = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
        [Environment]::SetEnvironmentVariable($name, $envValue, 'Process')
    }
    finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
        $secureValue.Dispose()
        $envValue = $null
    }
}
```

Garder cette fenêtre PowerShell ouverte pour compiler et démarrer l’application. À la fin, après l’avoir arrêtée, effacer les variables de cette session :

```powershell
foreach ($name in $passwordVariables) {
    Remove-Item "Env:$name" -ErrorAction SilentlyContinue
}
```

Les mots de passe sont encodés avant stockage. Si une valeur de démonstration est changée, l’initialiseur met à jour le hash du compte au démarrage suivant. Ne pas inscrire les valeurs dans ce README, dans un fichier du dépôt ou dans une commande conservée dans l’historique.

## Comptes de démonstration

Les identifiants sont définis par `DemoAccountInitializer`. Les mots de passe de connexion sont les valeurs saisies pour les variables correspondantes dans la section précédente.

| Rôle | Identifiant | Rattachement |
|---|---|---|
| Étudiant | `etudiant-info` | Filière `INFO` — Informatique |
| Étudiant | `etudiant-reseaux` | Filière `RESEAUX` — Réseaux |
| Responsable de filière | `responsable-info` | Filière `INFO` — Informatique |
| Responsable de filière | `responsable-reseaux` | Filière `RESEAUX` — Réseaux |
| Tuteur entreprise | `tuteur-alpha` | Entreprise `ALPHA` — Entreprise Alpha |
| Tuteur entreprise | `tuteur-beta` | Entreprise `BETA` — Entreprise Beta |

Les deux filières et les deux entreprises sont créées ou vérifiées avant les comptes. L’initialisation des comptes fictifs est active avec les profils `demo` et `test`.

## Compiler et démarrer

Depuis la racine du dépôt, dans la même fenêtre PowerShell où les six variables ont été saisies :

```powershell
mvn compile spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Le démarrage utilise H2 en mémoire et le port Spring Boot par défaut, **8080**. Ouvrir la page de connexion :

```text
http://localhost:8080/login
```

Pour arrêter l’application, revenir à la fenêtre PowerShell du serveur et appuyer sur `Ctrl+C`.

## Essai manuel de US-01

Répéter les étapes de connexion pour les six identifiants, en utilisant le mot de passe saisi pour leur variable correspondante :

1. Ouvrir `http://localhost:8080/login` et saisir l’identifiant et son mot de passe.
2. Vérifier que la connexion réussie redirige vers `/accueil`.
3. Vérifier que l’accueil affiche le même identifiant et le rôle attendu : `ROLE_ETUDIANT`, `ROLE_TUTEUR` ou `ROLE_RESPONSABLE`.
4. Utiliser **Se déconnecter**. La déconnexion est envoyée en POST avec la protection CSRF; la page de connexion indique ensuite que la session est fermée.
5. Après déconnexion, ouvrir `/accueil` directement. L’application doit rediriger vers `/login`.

Pour vérifier un échec de connexion, fournir un identifiant inexistant ou un mot de passe incorrect : l’application redirige vers `/login?error` et affiche un message d’identifiants invalides.

L’accueil est accessible à tout utilisateur authentifié. Comme aucune page métier dédiée ni route de production pour ces ressources n’est encore implémentée, les autorisations et refus propres aux quatre périmètres ne peuvent pas être exercés par navigation manuelle. Ils sont couverts par les tests automatisés. Les routes de contrôle présentes uniquement dans les tests ne sont pas des routes de production.

## Tests automatisés et rapports

Depuis la racine du projet :

```powershell
mvn clean verify
```

Les tests Surefire sont rapportés sous :

```text
target/surefire-reports/
```

Rapports JaCoCo globaux (HTML et XML) :

```text
target/site/jacoco/
```

Rapports JaCoCo métier US-01 (HTML et XML), filtrés sur `AccessScopeService` et `AccessScopeRepositoryAdapter` :

```text
target/site/jacoco-business/
```

## Dépannage

- **Le port 8080 est déjà utilisé :** arrêter l’autre application qui l’occupe, puis relancer StageFlow. Aucun port alternatif n’est configuré par le projet.
- **Variable manquante :** vérifier que les six invites ont été remplies dans la même fenêtre PowerShell que celle utilisée pour Maven. Le message de démarrage nomme les variables manquantes.
- **Connexion refusée :** vérifier l’identifiant exact du tableau et ressaisir le mot de passe configuré pour ce compte. Si le mot de passe vient d’être modifié, arrêter puis redémarrer l’application avec les six variables définies.
- **Démarrage en erreur :** vérifier Java et Maven avec `java -version` et `mvn -version`, lancer la commande depuis la racine contenant `pom.xml` et examiner le message d’erreur Maven/Spring affiché dans la console.
