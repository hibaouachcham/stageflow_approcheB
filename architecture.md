# StageFlow Lite — Architecture applicative

## 1. Objectif et périmètre

Cette architecture organise l’application web StageFlow Lite conformément aux exigences de `besoin.md` et aux documents acceptés `projet.md`, `specification.md` et `donnees.md`. Elle décrit les responsabilités, les échanges et les dépendances; elle ne commence pas l’implémentation.

L’application utilise Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Thymeleaf et H2 en développement. PostgreSQL demeure facultatif. Maven est l’outil de build validé. Aucun autre framework ou composant n’est introduit.

## 2. Vue d’ensemble

L’application est une application web monolithique rendue côté serveur. Les requêtes HTTP sont traitées par la couche de présentation, qui appelle des services applicatifs. Ceux-ci appliquent les règles métier et utilisent les composants d’accès aux données pour lire ou enregistrer l’état métier. Les pages HTML sont rendues avec Thymeleaf.

```text
Navigateur
    │ requêtes HTTP / réponses HTML
    ▼
Présentation web (contrôleurs MVC, formulaires, vues Thymeleaf)
    │ appels de cas d’usage
    ▼
Application et métier (services, règles, transitions, autorisations métier)
    │ opérations de lecture / écriture
    ▼
Accès aux données (interfaces de dépôt, implémentations Spring Data JPA)
    │
    ▼
Base de données : H2 en développement; PostgreSQL facultatif

Spring Security protège les requêtes entrantes et fournit l’identité authentifiée.
```

## 3. Couches et responsabilités

### 3.1 Présentation web

**Responsabilités :**

- exposer les parcours web rendus côté serveur;
- recevoir les formulaires et paramètres de recherche;
- convertir les entrées en appels de cas d’usage;
- sélectionner les vues Thymeleaf et leur fournir les données d’affichage;
- présenter les erreurs de formulaire, les refus d’accès et les erreurs fonctionnelles de manière adaptée à l’interface en français.

Cette couche ne porte pas les règles de transition, les contrôles de propriété des offres ou candidatures, ni les requêtes de persistance. Elle ne décide pas elle-même qu’une opération métier est permise.

### 3.2 Application et métier

**Responsabilités :**

- organiser les cas d’usage correspondant aux actions des trois rôles;
- appliquer les règles et transitions de `specification.md` et `donnees.md`;
- vérifier le périmètre métier de l’acteur pour une opération;
- coordonner la lecture et l’écriture des entités;
- produire les données du tableau de bord;
- enregistrer les changements de statut et leur auteur, date, ancien statut et nouveau statut conformément à RG-02.

Les opérations composites de l’acceptation d’une candidature coordonnent l’attribution d’un poste, le retrait automatique des autres candidatures actives et, si tous les postes sont attribués, le passage de l’offre à « pourvue ». Ces changements sont traités comme une même opération métier cohérente et leurs historiques utilisent l’utilisateur à l’origine de l’action.

Les règles métier n’appartiennent pas aux contrôleurs web ni aux composants de persistance.

### 3.3 Accès aux données

**Responsabilités :**

- fournir les opérations nécessaires pour charger et enregistrer Utilisateur, Filière, Entreprise, Offre, Candidature et Historique de statut;
- exécuter les recherches et agrégations nécessaires aux offres, candidatures et indicateurs;
- utiliser Spring Data JPA et la configuration de base de données retenue pour l’environnement.

Cette couche ne décide pas des droits d’accès ni des transitions métier. Elle ne renvoie pas de vues HTML et n’applique pas les parcours d’un rôle.

## 4. Composants et interactions

| Composant | Responsabilité | User Stories principales |
|---|---|---|
| Contrôleurs de session et de navigation | Recevoir la connexion et orienter vers les parcours accessibles selon le rôle | US-01 |
| Contrôleurs tuteur | Présenter les offres de l’entreprise, leur création/modification/soumission et les candidatures reçues | US-02, US-06 |
| Contrôleurs responsable | Présenter les offres soumises de la filière, les actions de publication/refus et le tableau de bord | US-03, US-09 |
| Contrôleurs étudiant | Présenter les offres publiées de la filière, la recherche, les candidatures, leur retrait et l’acceptation | US-04, US-05, US-07, US-08 |
| Services applicatifs | Exécuter les cas d’usage et appliquer les règles métier | US-01 à US-09 |
| Services de sécurité | Associer l’acteur authentifié à son rôle et contribuer aux contrôles d’accès côté serveur | US-01 à US-09 |
| Dépôts Spring Data JPA | Charger et enregistrer les entités métier et fournir les données du tableau de bord | US-01 à US-09 |
| Vues Thymeleaf | Rendre les formulaires, listes, détails, messages et indicateurs | US-01 à US-09 |

### 4.1 Parcours d’écriture type

1. Le navigateur envoie une requête à un contrôleur.
2. Spring Security vérifie l’authentification et les règles d’accès configurées pour la requête.
3. Le contrôleur transmet l’identité authentifiée et les données reçues au service du cas d’usage.
4. Le service vérifie les règles métier et le périmètre de l’acteur, charge les objets nécessaires via les dépôts, applique les changements et crée les historiques de statut requis.
5. Les dépôts Spring Data JPA enregistrent les changements.
6. Le contrôleur renvoie une vue Thymeleaf adaptée ou une réponse d’erreur de formulaire.

### 4.2 Parcours de consultation

Les contrôleurs transmettent les filtres et l’identité au service concerné. Le service impose le périmètre de rôle et de rattachement avant de demander les données aux dépôts. Les contrôleurs ne reçoivent que les données nécessaires à la vue. Cette règle s’applique notamment aux offres par filière, aux candidatures par étudiant ou entreprise et au tableau de bord du responsable.

## 5. Règles de dépendance

Le sens des dépendances est :

```text
Présentation → Application / métier → Accès aux données
```

- La présentation peut appeler l’application et le métier.
- L’application et le métier peuvent utiliser les dépôts d’accès aux données.
- L’accès aux données ne dépend ni de la présentation ni des contrôleurs.
- Les vues Thymeleaf ne contiennent pas de règles métier ni d’accès direct aux dépôts.
- Spring Security protège l’entrée HTTP; les services restent responsables des contrôles métier de propriété et de rattachement nécessaires à chaque opération.
- Aucun cycle de dépendance entre couches n’est autorisé.

## 6. Sécurité et authentification

- L’authentification utilise l’identifiant et le mot de passe exigés par EF-01 et Spring Security.
- Les mots de passe ne sont pas conservés en clair; aucun secret n’est enregistré dans le dépôt (ENF-01).
- Les contrôles de rôle et de périmètre sont appliqués côté serveur à chaque requête concernée, conformément à EF-02 et ENF-01.
- Le service métier vérifie également la propriété ou le rattachement de l’objet concerné : tuteur et entreprise de l’offre, responsable et filière ciblée, étudiant et candidature.
- Une tentative hors périmètre est refusée et ne doit pas exposer les données de l’objet demandé.
- Les comptes de démonstration sont fictifs et couvrent les trois rôles, au moins deux filières et deux entreprises.

La couche de présentation masque ou affiche les actions selon le rôle pour guider l’utilisateur, mais cette présentation ne remplace jamais les contrôles serveur.

## 7. Gestion des erreurs

- Les erreurs de saisie sont renvoyées au formulaire concerné avec des indications en français; elles ne déclenchent pas de changement métier partiel.
- Une transition ou une action interdite par une règle métier est refusée par le service applicatif et présentée comme une erreur fonctionnelle compréhensible.
- Un défaut d’authentification ou une absence de permission est traité par la sécurité web et ne révèle pas de données non autorisées.
- Un objet absent ou hors du périmètre de l’acteur ne doit pas conduire à divulguer son contenu.
- Les erreurs techniques sont distinguées des refus métier; les détails techniques ne sont pas exposés dans la page destinée à l’utilisateur.
- Les échecs d’une opération composée (acceptation, retraits automatiques, attribution et mise à jour de l’offre) ne doivent pas laisser une partie de ses changements métier enregistrée sans le reste.

## 8. Organisation proposée des packages

Le nom du package racine reste à définir conformément aux conventions encore à valider dans `projet.md`. Sous ce package, l’organisation proposée suit les couches :

```text
<package-racine>
├── web
│   ├── controller
│   ├── form
│   └── viewmodel
├── application
│   ├── service
│   └── error
├── domain
│   ├── user
│   ├── offer
│   ├── candidature
│   └── statushistory
├── persistence
│   └── repository
└── security
```

Cette organisation sépare les contrôleurs et objets d’interface, les services de cas d’usage, les concepts métier, les dépôts et les composants de sécurité. Elle ne fixe pas encore les noms de classes, les conventions de nommage ni le découpage final des packages.

## 9. Traçabilité des parcours

| Parcours | Composants impliqués | Données principales |
|---|---|---|
| Connexion et isolation des rôles (US-01) | Sécurité web, contrôleur de session, service de compte, dépôts | Utilisateur, Filière, Entreprise |
| Création, modification et soumission d’offre (US-02) | Contrôleur tuteur, service d’offre, dépôts, historique | Utilisateur, Offre, Filière, Entreprise, Historique de statut |
| Publication ou refus d’offre (US-03) | Contrôleur responsable, service de validation d’offre, dépôts, historique | Utilisateur, Offre, Filière, Historique de statut |
| Consultation et recherche (US-04) | Contrôleur étudiant, service de recherche d’offres, dépôts | Utilisateur, Offre, Filière |
| Dépôt de candidature (US-05) | Contrôleur étudiant, service de candidature, dépôts | Utilisateur, Offre, Candidature |
| Traitement d’une candidature (US-06) | Contrôleur tuteur, service de traitement, dépôts, historique | Utilisateur, Offre, Candidature, Historique de statut |
| Acceptation et attribution (US-07) | Contrôleur étudiant, service d’acceptation, dépôts, historique | Utilisateur, Offre, Candidature, Historique de statut |
| Retrait d’une candidature (US-08) | Contrôleur étudiant, service de retrait, dépôts, historique | Utilisateur, Candidature, Historique de statut |
| Tableau de bord (US-09) | Contrôleur responsable, service d’indicateurs, dépôts | Utilisateur, Filière, Offre, Candidature |

## 10. Choix architecturaux et justification

- **Application monolithique rendue côté serveur :** conforme à la stack client Spring Boot 3 et Thymeleaf et aux parcours web décrits, sans introduire une architecture distribuée.
- **Séparation présentation, application/métier et persistance :** place les règles dans les services métier et évite que les vues ou accès aux données contrôlent seuls les règles métier.
- **Spring Security et contrôles métier :** répond à l’exigence de droits vérifiés côté serveur et permet de vérifier aussi le rattachement concret de chaque objet demandé.
- **Spring Data JPA avec H2 en développement :** reprend les technologies déjà validées dans `projet.md` et les contraintes du client; PostgreSQL reste facultatif.
- **Historique créé dans les cas d’usage :** permet de conserver acteur, date, ancien et nouveau statut au même endroit que les transitions métier, conformément à RG-02.
- **Pas de choix de package racine ni de versions précises supplémentaires :** ces conventions et versions sont encore à définir dans `projet.md`.

## 11. Ambiguïtés métier conservées

L’architecture ne tranche pas les points encore ouverts dans les documents acceptés :

- les statuts de candidature considérés comme « actifs » pour la limite de cinq et les retraits automatiques;
- l’état ou fait de données correspondant à l’acceptation d’une candidature retenue;
- le comportement du taux de placement lorsque la filière ne compte aucun étudiant;
- le périmètre exact du nombre de candidatures du tableau de bord;
- les bornes de validation de la durée et du nombre de postes.

Les services concernés devront appliquer les décisions métier une fois ces points clarifiés. Aucune règle métier ou technologie supplémentaire n’est introduite par cette architecture.
