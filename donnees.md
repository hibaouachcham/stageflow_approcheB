# StageFlow Lite — Modèle de données métier

Ce document décrit les données nécessaires aux exigences de `besoin.md` et aux User Stories acceptées dans `specification.md`. Les types indiqués sont conceptuels; ils ne prescrivent ni type SQL, ni système de stockage, ni choix d’implémentation.

## Conventions de lecture

- **Identifiant** désigne une clé stable, sans prescrire son format technique.
- **Texte**, **entier**, **date-heure**, **booléen** et **état** sont des types conceptuels.
- Les règles marquées **à clarifier** reprennent les limites signalées dans `specification.md`; elles ne sont pas tranchées ici.
- Les données de démonstration sont fictives. Aucun mot de passe en clair ne doit être stocké.

## Entités

### Utilisateur

**Description :** compte d’une personne utilisant l’application, avec un rôle unique.

| Attribut | Type conceptuel | Obligatoire | Règle / source |
|---|---|---:|---|
| identifiant | Identifiant | Oui | Clé primaire; identifie le compte. |
| login | Texte | Oui | Identifiant utilisé pour la connexion (EF-01). |
| secretAuthentification | Donnée d’authentification protégée | Oui | Ne contient pas de mot de passe en clair (ENF-01). |
| rôle | État / énumération | Oui | Une valeur parmi étudiant, tuteur entreprise, responsable de filière (besoin, acteurs). |
| filière | Référence vers Filière | Selon le rôle | Requise pour un étudiant ou un responsable; sans objet pour un tuteur (besoin, acteurs). |
| entreprise | Référence vers Entreprise | Selon le rôle | Requise pour un tuteur; sans objet pour un étudiant ou un responsable (besoin, acteurs). |

**Relations et cardinalités :** un étudiant appartient à une filière; un responsable appartient à une filière; un tuteur appartient à une entreprise. Une filière peut être associée à plusieurs étudiants et responsables; une entreprise peut être associée à plusieurs tuteurs. Un utilisateur possède un seul rôle.

**Contraintes et validation :** la combinaison rôle/rattachement doit respecter les associations ci-dessus. Les requêtes doivent vérifier côté serveur les périmètres d’accès définis par EF-02 et ENF-01. Les données de démonstration couvrent les trois rôles, au moins deux filières et au moins deux entreprises (EF-01).

**User Stories :** US-01, US-02, US-03, US-04, US-05, US-06, US-07, US-08, US-09.

### Filière

**Description :** groupe auquel sont rattachés les étudiants et responsables et auquel les offres sont destinées.

| Attribut | Type conceptuel | Obligatoire | Règle / source |
|---|---|---:|---|
| identifiant | Identifiant | Oui | Clé primaire. |
| libellé | Texte | Oui | Permet d’identifier la filière dans l’application et sur une offre. |

**Relations et cardinalités :** une filière peut avoir zéro ou plusieurs étudiants, zéro ou plusieurs responsables, et zéro ou plusieurs offres ciblées. Chaque étudiant et responsable est rattaché à une filière; chaque offre cible une filière.

**Contraintes et validation :** une offre ne peut être examinée que par un responsable de sa filière; une candidature ne peut viser qu’une offre publiée de la filière de l’étudiant (EF-02, EF-04, RG-03).

**User Stories :** US-01, US-03, US-04, US-05, US-09.

### Entreprise

**Description :** organisation à laquelle appartiennent les tuteurs et dont les offres sont gérées par ces tuteurs.

| Attribut | Type conceptuel | Obligatoire | Règle / source |
|---|---|---:|---|
| identifiant | Identifiant | Oui | Clé primaire. |
| libellé | Texte | Oui | Permet d’identifier l’entreprise dans l’application et les données fictives. |

**Relations et cardinalités :** une entreprise peut avoir zéro ou plusieurs tuteurs et zéro ou plusieurs offres; chaque tuteur et chaque offre est rattaché à une entreprise.

**Contraintes et validation :** un tuteur ne peut gérer que les offres de son entreprise et leurs candidatures (EF-02, ENF-01).

**User Stories :** US-01, US-02, US-06.

### Offre

**Description :** proposition de stage publiée par un tuteur et destinée à une filière.

| Attribut | Type conceptuel | Obligatoire | Règle / source |
|---|---|---:|---|
| identifiant | Identifiant | Oui | Clé primaire. |
| titre | Texte | Oui | Champ demandé pour la création d’une offre (EF-03). |
| description | Texte | Oui | Champ demandé pour la création d’une offre (EF-03). |
| duréeSemaines | Entier | Oui | Durée en semaines, exprimée par EF-03. |
| lieu | Texte | Oui | Champ demandé pour la création et la recherche (EF-03, EF-05). |
| nombrePostes | Entier | Oui | Nombre de postes proposés (EF-03). |
| état | État / énumération | Oui | Brouillon, soumise, publiée ou pourvue; le refus ramène au brouillon suivant la clarification consignée dans `specification.md`. |
| tuteurPropriétaire | Référence vers Utilisateur | Oui | Doit désigner un utilisateur de rôle tuteur. |
| entreprise | Référence vers Entreprise | Oui | Entreprise du tuteur propriétaire. |
| filièreCiblée | Référence vers Filière | Oui | Filière à laquelle l’offre est destinée. |
| motifRefus | Texte | Facultatif | Motif fourni lors d’un refus (EF-04); le refus et ses données restent traçables dans l’historique de statut. |

**Relations et cardinalités :** chaque offre appartient à une entreprise, est gérée par un tuteur propriétaire et cible une filière. Une offre peut recevoir zéro ou plusieurs candidatures. Une offre possède zéro ou plusieurs entrées d’historique de statut.

**Cycle de vie :**

```text
brouillon → soumise → publiée → pourvue
                 └─ refusée → brouillon
```

« Refusée » est l’action de refus et sa destination est « brouillon »; elle n’est pas un état persistant distinct dans le cycle. Une offre refusée peut être corrigée puis soumise de nouveau. L’offre devient « pourvue » lorsque tous ses postes sont attribués (EF-03, EF-04, EF-08, RG-01 et clarification du groupe).

**Contraintes et validation :** seul le tuteur propriétaire peut modifier ou soumettre l’offre; seul un responsable de la filière ciblée peut la publier ou la refuser. Chaque changement d’état doit être historisé (EF-02, EF-03, EF-04, RG-02).

**User Stories :** US-02, US-03, US-04, US-05, US-07, US-09.

### Candidature

**Description :** candidature déposée par un étudiant sur une offre publiée.

| Attribut | Type conceptuel | Obligatoire | Règle / source |
|---|---|---:|---|
| identifiant | Identifiant | Oui | Clé primaire. |
| lettreMotivation | Texte | Oui | Texte fourni lors de la candidature (EF-06). |
| état | État / énumération | Oui | Au dépôt : soumise. Les états et transitions explicitement nommés sont soumise, en étude, retenue, refusée et retirée, selon les règles ci-dessous. |
| étudiant | Référence vers Utilisateur | Oui | Doit désigner un utilisateur de rôle étudiant. |
| offre | Référence vers Offre | Oui | Offre visée. |
| posteAttribué | Indicateur conceptuel | Oui | Indique si l’acceptation par l’étudiant a attribué un poste de l’offre (EF-08); initialement faux lors du dépôt. |

**Relations et cardinalités :** chaque candidature appartient à un étudiant et vise une offre. Un étudiant peut avoir zéro ou plusieurs candidatures; une offre peut recevoir zéro ou plusieurs candidatures. Chaque paire étudiant/offre ne peut avoir qu’une candidature (EF-06). Une candidature possède zéro ou plusieurs entrées d’historique de statut.

**Cycle de vie et transitions :**

- Le dépôt crée une candidature « soumise ».
- Le tuteur fait passer une candidature de « soumise » à « en étude », puis de « en étude » à « retenue » ou « refusée » (EF-07).
- L’étudiant peut retirer une candidature tant qu’elle n’est pas « retenue »; l’état correspondant est « retirée » (EF-09).
- L’étudiant peut accepter une candidature « retenue »; cette acceptation attribue un poste et retire automatiquement ses autres candidatures actives (EF-08).
- **À clarifier :** `besoin.md` ne nomme pas un nouvel état pour une candidature retenue que l’étudiant accepte. Aucun état additionnel n’est choisi ici.

**Contraintes et validation :** la candidature vise une offre publiée de la filière de l’étudiant (RG-03); il ne peut exister qu’une candidature par paire étudiant/offre (EF-06); le plafond est de cinq candidatures actives par étudiant (EF-06). La définition des états considérés actifs reste à clarifier. Le tuteur ne peut traiter que les candidatures reçues pour les offres de son entreprise; l’étudiant ne peut consulter et modifier que ses propres candidatures (EF-02, ENF-01).

**User Stories :** US-01, US-05, US-06, US-07, US-08, US-09.

### Historique de statut

**Description :** trace de chaque changement de statut d’une offre ou d’une candidature, conformément à RG-02.

| Attribut | Type conceptuel | Obligatoire | Règle / source |
|---|---|---:|---|
| identifiant | Identifiant | Oui | Clé primaire. |
| ancienÉtat | État | Oui | État avant le changement. |
| nouvelÉtat | État | Oui | État après le changement. |
| auteur | Référence vers Utilisateur | Oui | Utilisateur ayant effectué le changement. |
| dateHeure | Date-heure | Oui | Moment du changement. |
| offre | Référence vers Offre | Selon le type d’objet | Renseignée pour un changement d’état d’offre. |
| candidature | Référence vers Candidature | Selon le type d’objet | Renseignée pour un changement d’état de candidature. |
| motifRefus | Texte | Facultatif | Motif associé à un refus d’offre (EF-04). |

**Relations et cardinalités :** chaque entrée concerne exactement une offre ou une candidature. Une offre et une candidature peuvent chacune avoir zéro ou plusieurs entrées d’historique; chaque entrée a un seul auteur.

**Contraintes et validation :** une entrée doit référencer exactement un objet métier (offre ou candidature), et conserver l’auteur, la date, l’ancien état et le nouvel état. Pour un changement automatique déclenché par une action utilisateur, notamment le retrait automatique des autres candidatures ou le passage de l’offre à « pourvue », l’auteur enregistré est l’utilisateur à l’origine de l’action déclenchante. Un refus d’offre conserve son motif conformément à EF-04. L’historique couvre les changements d’état d’offre et de candidature, y compris soumission, publication, refus, traitement, retrait, acceptation si elle entraîne un changement d’état, et attribution qui fait passer une offre à « pourvue » (RG-02).

**User Stories :** US-02, US-03, US-06, US-07, US-08.

## Relations principales

```text
Filière 1 ─── 0..* Utilisateur (étudiant ou responsable)
Entreprise 1 ─── 0..* Utilisateur (tuteur)
Entreprise 1 ─── 0..* Offre ─── 1 Filière ciblée
Utilisateur (tuteur) 1 ─── 0..* Offre
Utilisateur (étudiant) 1 ─── 0..* Candidature ─── 1 Offre
Offre 1 ─── 0..* Historique de statut
Candidature 1 ─── 0..* Historique de statut
Utilisateur (auteur) 1 ─── 0..* Historique de statut
```

La contrainte d’unicité étudiant/offre s’applique aux candidatures. Les cardinalités décrivent les associations métier; elles ne prescrivent pas un schéma de base de données.

## Règles d’intégrité transversales

1. Une référence vers un utilisateur doit respecter le rôle attendu par l’association (étudiant, tuteur ou responsable).
2. L’entreprise portée par une offre doit être celle du tuteur propriétaire.
3. Les droits de lecture et d’action sont vérifiés côté serveur à chaque requête concernée (EF-02, ENF-01).
4. Une candidature ne peut viser qu’une offre publiée ciblant la filière de son étudiant (RG-03).
5. Une candidature par paire étudiant/offre et cinq candidatures actives au maximum sont autorisées; la définition précise de « active » reste en attente de clarification (EF-06).
6. L’attribution de postes ne peut dépasser le nombre de postes de l’offre; l’offre est « pourvue » lorsque tous les postes sont attribués (EF-08).
7. Chaque changement d’état d’offre ou de candidature est accompagné de son historique complet (RG-02).
8. La publication et le refus d’une offre sont réservés au responsable de la filière ciblée; après refus, l’offre revient en brouillon selon la clarification du groupe (EF-04).

## Informations à clarifier ultérieurement

- Quels états de candidature sont comptés comme « actifs » pour la limite de cinq candidatures et le retrait automatique?
- Quel état ou fait de données matérialise l’acceptation par l’étudiant d’une candidature retenue, puisque le besoin ne nomme pas le nouvel état?
- Comment calculer et présenter le taux de placement lorsqu’une filière ne compte aucun étudiant?
- Le nombre de candidatures du tableau de bord inclut-il tous les états ou un sous-ensemble? Le besoin ne le précise pas.
- Les limites de valeurs (par exemple les bornes de durée et de nombre de postes) ne sont pas définies dans le besoin; aucune validation numérique supplémentaire n’est fixée ici.
