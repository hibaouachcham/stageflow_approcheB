# StageFlow Lite — Spécification fonctionnelle

Cette spécification décline les exigences de `besoin.md` en User Stories et critères d’acceptation vérifiables. Elle s’appuie également sur les décisions acceptées dans `projet.md`.

## Décision de clarification du groupe — cycle de vie des offres

Le groupe retient la règle explicitement décrite par EF-04 : lorsqu’une offre soumise est refusée par le responsable de la filière ciblée, elle revient au statut « brouillon ». Le tuteur peut alors la corriger et la soumettre de nouveau.

RG-01 est interprétée avec cette exception. La clarification résout la contradiction entre EF-04 et la formulation « Aucun autre passage n’est permis » de RG-01. Elle constitue une décision de clarification du groupe; elle ne modifie pas le document du client `besoin.md`, qui reste inchangé.

## US-01 — Se connecter et accéder aux données autorisées

**Acteur :** tout utilisateur (étudiant, tuteur entreprise ou responsable de filière).

**User Story :** En tant qu’utilisateur, je veux me connecter avec mon identifiant et mon mot de passe afin d’accéder aux fonctions et aux données autorisées pour mon rôle.

**Critères d’acceptation :**

- **US01-CA01 :** un utilisateur disposant d’identifiants valides peut ouvrir une session; des identifiants invalides ne donnent pas accès à une session authentifiée. (EF-01)
- **US01-CA02 :** des comptes de démonstration fictifs couvrent chacun des trois rôles, au moins deux filières et au moins deux entreprises. (EF-01)
- **US01-CA03 :** l’étudiant ne peut consulter que ses propres candidatures; le tuteur ne peut consulter que les offres de son entreprise et les candidatures reçues pour ces offres; le responsable ne peut consulter que les offres de sa filière. Toute tentative hors périmètre est refusée côté serveur. (EF-02, ENF-01)
- **US01-CA04 :** aucun mot de passe n’est stocké en clair et aucun secret n’est présent dans le dépôt. (ENF-01)

**Règles métier :** chaque utilisateur a un seul rôle et est rattaché à une filière (étudiant ou responsable) ou à une entreprise (tuteur). Les autorisations sont contrôlées côté serveur sur chaque requête concernée.

**Dépendances :** aucune dépendance fonctionnelle; dépend des comptes fictifs et de la configuration de sécurité de l’application.

**Tests nécessaires :**

- **Unitaires :** US01-CA01, US01-CA03 — vérifier les règles d’authentification et d’autorisation.
- **Intégration :** US01-CA01, US01-CA02, US01-CA03, US01-CA04 — vérifier l’authentification, les comptes de démonstration et les refus d’accès par rôle et périmètre.
- **Bout en bout :** US01-CA01, US01-CA02, US01-CA03 — vérifier la connexion des rôles de démonstration et l’accès/refus aux écrans et données correspondants.

## US-02 — Créer, modifier et soumettre une offre

**Acteur :** tuteur entreprise.

**User Story :** En tant que tuteur, je veux créer et modifier une offre de stage puis la soumettre afin de la faire examiner par le responsable de la filière ciblée.

**Critères d’acceptation :**

- **US02-CA01 :** le tuteur peut créer une offre comportant un titre, une description, une filière ciblée, une durée en semaines, un lieu et un nombre de postes; l’offre créée est au statut « brouillon ». (EF-03)
- **US02-CA02 :** le tuteur peut modifier les informations de son offre en brouillon. (EF-03)
- **US02-CA03 :** le tuteur peut soumettre une offre en brouillon quand elle est prête; l’offre passe alors au statut « soumise ». (EF-03, RG-01)
- **US02-CA04 :** un tuteur ne peut pas créer, modifier ou soumettre une offre au nom d’une autre entreprise. (EF-02, ENF-01)
- **US02-CA05 :** la transition de l’offre de « brouillon » à « soumise » est historisée avec l’auteur, la date, l’ancien statut et le nouveau statut. (RG-02)

**Règles métier :** une offre nouvellement créée est en brouillon. La soumission fait passer l’offre de « brouillon » à « soumise ».

**Dépendances :** US-01 pour l’identification du tuteur et le contrôle de son entreprise.

**Tests nécessaires :**

- **Unitaires :** US02-CA01, US02-CA03, US02-CA05 — vérifier l’état initial, la transition de soumission et les données d’historique (auteur, date, ancien statut, nouveau statut).
- **Intégration :** US02-CA01 à US02-CA05 — vérifier la persistance des champs, la modification, la soumission, l’historique de la soumission et l’isolation par entreprise.
- **Bout en bout :** US02-CA01 à US02-CA04 — créer, modifier et soumettre une offre avec un tuteur, puis vérifier le refus d’une action sur l’offre d’une autre entreprise.

## US-03 — Examiner une offre soumise

**Acteur :** responsable de filière.

**User Story :** En tant que responsable, je veux publier une offre soumise de ma filière ou la refuser avec un motif afin de contrôler les offres proposées aux étudiants.

**Critères d’acceptation :**

- **US03-CA01 :** le responsable peut publier une offre soumise qui cible sa filière; l’offre passe au statut « publiée ». (EF-04, RG-01)
- **US03-CA02 :** le responsable peut refuser une offre soumise en fournissant un motif; l’offre revient au statut « brouillon ». (EF-04 et décision de clarification ci-dessus)
- **US03-CA03 :** après un refus, le tuteur propriétaire peut corriger l’offre en brouillon et la soumettre à nouveau. (EF-03, EF-04 et décision de clarification ci-dessus)
- **US03-CA04 :** un responsable ne peut ni publier ni refuser une offre ciblant une autre filière. (EF-02, EF-04, ENF-01)
- **US03-CA05 :** la publication d’une offre et son refus sont chacun historisés avec l’auteur, la date, l’ancien statut et le nouveau statut. (RG-02)

**Règles métier :** seules les offres soumises de la filière du responsable peuvent être examinées. La publication mène de « soumise » à « publiée ». Le refus exige un motif et ramène l’offre à « brouillon »; ce retour est l’exception clarifiée à RG-01.

**Dépendances :** US-01 pour le rôle et la filière du responsable; US-02 pour l’existence d’offres soumises.

**Tests nécessaires :**

- **Unitaires :** US03-CA01 à US03-CA03, US03-CA05 — vérifier les transitions de publication et de refus, le motif, la resoumission après correction et les données d’historique (auteur, date, ancien statut, nouveau statut).
- **Intégration :** US03-CA01 à US03-CA05 — vérifier les transitions persistées, leurs historiques et le contrôle de la filière.
- **Bout en bout :** US03-CA01 à US03-CA04 — publier une offre soumise ou la refuser avec motif, puis vérifier les droits d’un responsable d’une autre filière.

## US-04 — Consulter et rechercher les offres publiées

**Acteur :** étudiant.

**User Story :** En tant qu’étudiant, je veux consulter les offres publiées de ma filière et les rechercher par mot-clé ou par lieu afin de trouver un stage qui me convient.

**Critères d’acceptation :**

- **US04-CA01 :** l’étudiant voit les offres publiées ciblant sa filière. (EF-05, RG-03)
- **US04-CA02 :** l’étudiant peut filtrer les offres par mot-clé. (EF-05)
- **US04-CA03 :** l’étudiant peut filtrer les offres par lieu. (EF-05)
- **US04-CA04 :** les offres non publiées et les offres ciblant une autre filière ne sont pas proposées à l’étudiant comme offres consultables. (EF-02, EF-05, RG-03)

**Règles métier :** la consultation des offres destinées à l’étudiant est limitée aux offres publiées de sa filière.

**Dépendances :** US-01 pour l’identité et la filière de l’étudiant; US-03 pour les offres publiées.

**Tests nécessaires :**

- **Unitaires :** US04-CA02, US04-CA03 — vérifier le filtrage par mot-clé et par lieu.
- **Intégration :** US04-CA01 à US04-CA04 — vérifier les résultats selon le statut, la filière et les filtres.
- **Bout en bout :** US04-CA01 à US04-CA04 — consulter les offres et effectuer chacune des recherches avec un étudiant de démonstration.

## US-05 — Candidater à une offre

**Acteur :** étudiant.

**User Story :** En tant qu’étudiant, je veux envoyer une candidature avec une lettre de motivation à une offre publiée de ma filière afin que le tuteur puisse l’examiner.

**Critères d’acceptation :**

- **US05-CA01 :** l’étudiant peut candidater à une offre publiée de sa filière en fournissant une lettre de motivation sous forme de texte; la candidature est créée au statut « soumise ». (EF-06, RG-03)
- **US05-CA02 :** l’étudiant ne peut pas candidater à une offre non publiée ou ciblant une autre filière. (EF-02, RG-03)
- **US05-CA03 :** un étudiant ne peut avoir qu’une candidature par offre. (EF-06)
- **US05-CA04 :** un étudiant ne peut pas dépasser cinq candidatures actives. (EF-06)

**Règles métier :** une candidature n’est permise que sur une offre publiée de la filière de l’étudiant. La limite est de cinq candidatures actives par étudiant; la définition précise des statuts considérés actifs reste à clarifier, car `besoin.md` ne la détaille pas.

**Dépendances :** US-01 pour l’identité et la filière de l’étudiant; US-04 pour les offres consultables.

**Tests nécessaires :**

- **Unitaires :** US05-CA02 à US05-CA04 — vérifier les conditions d’éligibilité, l’unicité et la limite d’activité.
- **Intégration :** US05-CA01 à US05-CA04 — vérifier la création, le statut initial, la persistance du texte et les règles de rejet.
- **Bout en bout :** US05-CA01 à US05-CA04 — déposer une candidature valide et vérifier les refus de candidature hors filière, répétée ou au-delà de la limite.

## US-06 — Traiter les candidatures reçues

**Acteur :** tuteur entreprise.

**User Story :** En tant que tuteur, je veux faire avancer les candidatures reçues pour mes offres de « soumise » à « en étude », puis à « retenue » ou « refusée », afin de communiquer leur issue aux étudiants.

**Critères d’acceptation :**

- **US06-CA01 :** le tuteur peut faire passer une candidature de « soumise » à « en étude ». (EF-07)
- **US06-CA02 :** le tuteur peut faire passer une candidature « en étude » à « retenue » ou « refusée ». (EF-07)
- **US06-CA03 :** le tuteur ne peut traiter que les candidatures reçues pour les offres de son entreprise. (EF-02, ENF-01)
- **US06-CA04 :** chaque changement de statut de candidature conserve qui l’a effectué, quand, l’ancien statut et le nouveau statut. (RG-02)

**Règles métier :** les transitions prévues sont « soumise » → « en étude » → (« retenue » ou « refusée »). Les transitions de statut sont historisées.

**Dépendances :** US-01 pour l’identité et l’entreprise du tuteur; US-05 pour les candidatures soumises.

**Tests nécessaires :**

- **Unitaires :** US06-CA01, US06-CA02, US06-CA04 — vérifier les transitions prévues et la création des informations d’historique.
- **Intégration :** US06-CA01 à US06-CA04 — vérifier les transitions persistées, leur historique et l’isolation par entreprise.
- **Bout en bout :** US06-CA01 à US06-CA04 — traiter une candidature avec le tuteur propriétaire et vérifier l’accès refusé à un autre tuteur.

## US-07 — Accepter une candidature retenue et attribuer un poste

**Acteur :** étudiant.

**User Story :** En tant qu’étudiant, je veux accepter une candidature retenue afin qu’un poste me soit attribué et que mes autres candidatures actives soient retirées.

**Critères d’acceptation :**

- **US07-CA01 :** l’étudiant peut accepter une candidature qui lui appartient et qui est au statut « retenue ». (EF-08)
- **US07-CA02 :** lors de l’acceptation, un poste de l’offre concernée est attribué à l’étudiant. (EF-08)
- **US07-CA03 :** lors de l’acceptation, les autres candidatures actives de l’étudiant sont automatiquement retirées. (EF-08)
- **US07-CA04 :** l’offre passe au statut « pourvue » quand tous ses postes sont attribués. (EF-08, RG-01)
- **US07-CA05 :** l’étudiant ne peut pas accepter une candidature d’un autre étudiant ou qui n’est pas retenue. (EF-02, EF-08, ENF-01)
- **US07-CA06 :** chaque changement de statut de candidature ou d’offre déclenché par cette opération est historisé avec l’auteur, la date, l’ancien et le nouveau statut. (RG-02)

**Règles métier :** seule une candidature retenue appartenant à l’étudiant peut être acceptée. L’acceptation attribue un poste, retire les autres candidatures actives de cet étudiant et rend l’offre « pourvue » lorsque tous ses postes sont attribués.

**Dépendances :** US-05 pour la candidature; US-06 pour sa mise au statut « retenue ».

**Tests nécessaires :**

- **Unitaires :** US07-CA01 à US07-CA06 — vérifier l’éligibilité, l’attribution, les retraits automatiques, le statut « pourvue » et l’historique.
- **Intégration :** US07-CA01 à US07-CA06 — vérifier la cohérence persistée de l’acceptation, des postes, des candidatures retirées et des historiques.
- **Bout en bout :** US07-CA01 à US07-CA06 — accepter une candidature retenue et vérifier les effets visibles ainsi que les refus d’acceptation non autorisée.

## US-08 — Retirer une candidature

**Acteur :** étudiant.

**User Story :** En tant qu’étudiant, je veux retirer une de mes candidatures qui n’est pas retenue afin de ne plus être considéré pour cette offre.

**Critères d’acceptation :**

- **US08-CA01 :** l’étudiant peut retirer sa candidature tant qu’elle n’est pas au statut « retenue ». (EF-09)
- **US08-CA02 :** l’étudiant ne peut pas retirer une candidature appartenant à un autre étudiant. (EF-02, ENF-01)
- **US08-CA03 :** le changement de statut consécutif au retrait est historisé avec l’auteur, la date, l’ancien et le nouveau statut. (RG-02)

**Règles métier :** une candidature retenue ne peut pas être retirée par cette action. Les changements de statut sont historisés.

**Dépendances :** US-05 pour l’existence de la candidature.

**Tests nécessaires :**

- **Unitaires :** US08-CA01, US08-CA03 — vérifier la condition de retrait et son historique.
- **Intégration :** US08-CA01 à US08-CA03 — vérifier la persistance du retrait et le contrôle du propriétaire.
- **Bout en bout :** US08-CA01 à US08-CA03 — retirer une candidature non retenue et vérifier le refus pour une candidature retenue ou appartenant à un autre étudiant.

## US-09 — Consulter le tableau de bord de la filière

**Acteur :** responsable de filière.

**User Story :** En tant que responsable, je veux consulter les indicateurs de ma filière afin de suivre les offres et le placement des étudiants.

**Critères d’acceptation :**

- **US09-CA01 :** le tableau de bord présente le nombre d’offres par statut pour la filière du responsable. (EF-10)
- **US09-CA02 :** le tableau de bord présente le nombre de candidatures de la filière. (EF-10)
- **US09-CA03 :** le tableau de bord présente le taux de placement de la filière, calculé comme le nombre d’étudiants ayant accepté un stage divisé par le nombre d’étudiants de la filière. (EF-10)
- **US09-CA04 :** le responsable ne peut consulter que les indicateurs de sa filière. (EF-02, ENF-01)

**Règles métier :** les indicateurs sont limités à la filière du responsable. Le taux de placement suit la formule donnée par EF-10 : étudiants ayant accepté un stage / étudiants de la filière.

**Dépendances :** US-01 pour la filière du responsable; US-02 à US-08 pour les offres et candidatures concernées.

**Tests nécessaires :**

- **Unitaires :** US09-CA01 à US09-CA03 — vérifier les décomptes et le calcul du taux à partir de données contrôlées.
- **Intégration :** US09-CA01 à US09-CA04 — vérifier les agrégats persistés/restitués et leur limitation à la filière.
- **Bout en bout :** US09-CA01 à US09-CA04 — consulter le tableau de bord avec un responsable et vérifier les indicateurs et le cloisonnement entre filières.

## Couverture des exigences

| Exigence | User Story(s) |
|---|---|
| EF-01 | US-01 |
| EF-02 | US-01 à US-09, selon le périmètre de chaque rôle |
| EF-03 | US-02 |
| EF-04 | US-03 |
| EF-05 | US-04 |
| EF-06 | US-05 |
| EF-07 | US-06 |
| EF-08 | US-07 |
| EF-09 | US-08 |
| EF-10 | US-09 |
| RG-01 | US-02, US-03, US-07 et clarification en tête du document |
| RG-02 | US-02, US-03, US-06, US-07, US-08 |
| RG-03 | US-04, US-05 |
| ENF-01 | US-01 à US-09, contrôle des droits; sécurité et secrets détaillés dans US-01 |
| ENF-02 | Exigence transversale de qualité : au moins 60 % de couverture de la logique métier et respect du Quality Gate SonarQube du cours; vérification selon `projet.md` et les étapes de sprint |
| ENF-03 | Exigence transversale de démarrage avec une commande et données fictives; vérification selon `projet.md` et les étapes de sprint |
| ENF-04 | Exigence transversale d’interface en français utilisable au clavier; vérification sur les parcours bout en bout concernés |

## Ambiguïtés et limites à conserver

- `besoin.md` ne précise pas le comportement numérique du taux de placement si la filière ne compte aucun étudiant. Aucun comportement supplémentaire n’est imposé ici; ce cas devra être clarifié avant de fixer un critère de résultat chiffré.
- `besoin.md` ne précise pas quels statuts de candidature sont comptés comme « actifs » pour la limite de cinq candidatures. Cette définition devra être clarifiée avant de fixer les cas limites correspondants.
- `besoin.md` ne définit pas plus précisément le contenu exact du « nombre de candidatures » affiché au tableau de bord. La présente spécification le limite au périmètre de la filière, sans ajouter de sous-catégories ou de filtres de statut.
- Les exigences non fonctionnelles transversales sont identifiées dans la couverture ci-dessus; elles ne constituent pas de nouvelles User Stories fonctionnelles.
