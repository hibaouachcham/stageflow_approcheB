# StageFlow Lite — Document de référence du projet

## 1. Nom et contexte

**Nom :** StageFlow Lite.

Les offres de stage de l’établissement circulent actuellement par e-mail. Les étudiants ont du mal à connaître les offres encore ouvertes, les entreprises reçoivent les candidatures sans suivi centralisé et le responsable de filière ne dispose pas d’une vue d’ensemble. StageFlow Lite centralise la publication des offres et le suivi des candidatures jusqu’à l’attribution des postes.

Les acteurs sont les étudiants, les tuteurs entreprise et les responsables de filière. Le périmètre fonctionnel détaillé sera défini dans `specification.md`, après validation de ce document.

## 2. Stack technique

Les contraintes suivantes sont imposées par le client dans `besoin.md` :

- Java 21 ;
- Spring Boot 3 ;
- Spring Security ;
- Spring Data JPA ;
- interface web rendue côté serveur avec Thymeleaf ;
- H2 en développement ;
- PostgreSQL facultatif, en complément de H2.

**Outil de build validé par le groupe :** Maven.

Les versions précises des composants, les paramètres de configuration et les choix techniques complémentaires restent à préciser et à valider. Aucune dépendance supplémentaire n’est décidée dans ce document.

## 3. Modèle d’IA utilisé

Le modèle et le niveau d’effort réellement sélectionnés dans Codex CLI restent à confirmer.

**Paramètres de référence de l’Approche A :** Codex CLI 0.178.0, GPT-6-Luna, effort Medium.

## 4. Conventions de code et d’organisation

Les conventions détaillées de nommage, de formatage, d’organisation des packages et de gestion des branches restent à définir et à valider par le groupe. Elles ne sont pas présumées dans ce document.

Le code devra respecter les règles de dépendance qui seront définies dans `architecture.md`, une fois ce document préparé et accepté. Les documents de référence sont préparés dans l’ordre défini par `AGENTS.md` : projet, spécification, données, architecture.

## 5. Commandes prévues

Avec Maven installé et depuis la racine du projet :

```text
mvn spring-boot:run
mvn test
```

La première commande est prévue pour lancer l’application en développement avec H2 et les données de démonstration fictives. La seconde exécute les tests. Les commandes exactes de compilation, d’empaquetage, de lancement avec PostgreSQL et d’analyse SonarQube restent à préciser avec la configuration du projet.

## 6. Configuration de l’environnement

- Le développement utilise H2.
- PostgreSQL est une option complémentaire ; son activation et ses paramètres restent à définir.
- L’application doit démarrer avec une seule commande et ses données de démonstration fictives.
- Les comptes de démonstration doivent être fictifs et couvrir chaque rôle, au moins deux filières et deux entreprises.
- Les paramètres sensibles doivent être fournis par une configuration d’environnement appropriée et ne doivent pas être enregistrés en clair dans le dépôt.

## 7. Definition of Done

Une fonctionnalité est considérée terminée lorsque :

- elle répond aux critères d’acceptation validés de la User Story concernée ;
- les droits d’accès sont vérifiés côté serveur sur chaque requête concernée ;
- les tests associés sont exécutés et leurs résultats sont consignés ;
- la couverture des tests atteint au moins 60 % sur la logique métier ;
- le Quality Gate SonarQube du cours est respecté ; ses paramètres exacts restent à préciser ;
- l’interface concernée est en français et utilisable au clavier ;
- aucun secret ni mot de passe en clair n’est ajouté au dépôt ;
- l’application démarre avec une seule commande et les données de démonstration fictives.

Cette définition sera appliquée avec les étapes de validation décrites dans `AGENTS.md`.

## 8. Sécurité et gestion des secrets

Les droits d’accès doivent être vérifiés côté serveur à chaque requête. Les utilisateurs ne doivent accéder qu’aux données autorisées pour leur rôle, conformément aux exigences du client.

Aucun mot de passe ne doit être stocké en clair et aucun secret ne doit être commité. Les données de démonstration sont fictives ; aucune donnée personnelle réelle ne doit être utilisée.

## 9. Qualité et analyse

Le projet doit respecter le Quality Gate SonarQube du cours et atteindre une couverture de tests d’au moins 60 % sur la logique métier, conformément à `besoin.md`. Les seuils, paramètres de projet, modalités d’exécution de l’analyse et autres critères détaillés sont à préciser ultérieurement avec la configuration du cours.

Les résultats des tests et des analyses SonarQube ne seront consignés qu’après leur exécution effective.

## 10. Décisions restant à prendre

- versions précises de Java, Spring Boot et des dépendances compatibles ;
- conventions de code et d’organisation détaillées ;
- configuration PostgreSQL et commande de lancement associée ;
- configuration et paramètres du Quality Gate SonarQube du cours ;
- commandes d’empaquetage et d’analyse adaptées à la configuration finale.
