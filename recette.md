# Cahier de recette — StageFlow Lite

Version : v1. Rédigé le 2 janvier 2027.

## 1. Objet

Ce cahier sert à vérifier, du point de vue des utilisateurs, trois applications réalisées à partir du même besoin : A1, A2 et B. Les scénarios et les résultats attendus sont les mêmes pour les trois.

- **Source :** les scénarios sont tirés de `besoin.md` uniquement. Ils ne supposent aucun écran particulier.
- **Gel :** le cahier est gelé par le tag Git `recette/v1`. Après ce tag, aucun scénario ne change. Seuls les résultats sont remplis.
- **Limite à signaler dans le rapport :** ce cahier a été rédigé après le Sprint 7 de B, alors que le sujet prévoyait sa rédaction avant l’approche B.

## 2. Règles d’exécution

1. Chaque scénario part d’une application qui vient de démarrer, avec ses seules données de démonstration. Son préalable est préparé au moyen de l’application. Aucun scénario ne dépend d’un autre.
2. Les scénarios sont exécutés de la même façon sur A1, A2 et B, à la main ou par un script commun. Les adresses, les comptes et les mots de passe propres à une application ne figurent pas dans ce cahier.
3. Un scénario est réussi si **tout** le résultat attendu est constaté.
4. Aucun code n’est corrigé pendant l’exécution. Un échec est noté tel quel.
5. Pour chaque scénario, on conserve la date, la version testée, le constat et une preuve (page enregistrée ou capture), sans mot de passe visible.

| Résultat | Signification |
|---|---|
| `[x]` | Réussi |
| `[-]` | Échec. Une fonction absente est un échec, avec la mention « non implémenté » |
| `[b]` | Bloqué : le préalable n’a pas pu être préparé. Compte comme non réussi |
| `[ ]` | Pas encore exécuté |

## 3. Acteurs et données

| Repère | Acteur | Rattachement |
|---|---|---|
| E1 | Étudiant | Filière F1 |
| E2 | Étudiant | Filière F2 |
| T1 | Tuteur entreprise | Première entreprise |
| T2 | Tuteur entreprise | Seconde entreprise |
| R1 | Responsable de filière | Filière F1 |
| R2 | Responsable de filière | Filière F2 |

Chaque repère correspond à un compte de démonstration fictif de l’application testée. Sauf indication contraire, les offres des préalables sont créées par T1, avec un seul poste.

Le besoin ne définit pas une candidature « active ». Les scénarios considèrent comme actives les candidatures « soumises » et « en étude ».

## 4. Scénarios

### EF-01 — Connexion et comptes

#### R-EF01-01 — Connexion de chaque rôle   (EF-01)

- **Préalable :** les comptes de démonstration existent.
- **Action :** se connecter tour à tour avec E1, E2, T1, T2, R1 et R2, en se déconnectant entre chaque compte.
- **Attendu :** chaque connexion réussit et donne accès aux fonctions du rôle. Les comptes couvrent les trois rôles, deux filières et deux entreprises.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF01-02 — Refus d’un mauvais mot de passe   (EF-01)

- **Préalable :** le compte de E1 existe.
- **Action :** tenter de se connecter avec l’identifiant de E1 et un mot de passe incorrect.
- **Attendu :** la connexion est refusée, avec un message. Aucune fonction réservée aux utilisateurs connectés n’est accessible.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-02 — Droits d’accès

#### R-EF02-01 — Un étudiant n’accède pas aux candidatures d’un autre   (EF-02)

- **Préalable :** E1 a candidaté à une offre publiée de F1.
- **Action :** connecté avec E2, consulter ses candidatures, puis tenter d’accéder à celle de E1, y compris par son adresse directe si elle en a une.
- **Attendu :** la candidature de E1 n’apparaît pas et tout accès direct est refusé. Ni l’offre concernée ni la lettre ne sont affichées. E1 voit toujours sa candidature.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF02-02 — Un tuteur n’accède pas aux données d’une autre entreprise   (EF-02)

- **Préalable :** T1 a une offre publiée, qui a reçu une candidature de E1.
- **Action :** connecté avec T2, consulter ses offres et ses candidatures reçues, puis tenter d’accéder à l’offre de T1 et à sa candidature, y compris par leur adresse directe.
- **Attendu :** ni l’offre ni la candidature n’apparaissent et tout accès direct est refusé, sans afficher leur contenu. T1 voit toujours les deux.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF02-03 — Un responsable n’accède pas aux offres d’une autre filière   (EF-02)

- **Préalable :** T1 a soumis une offre ciblant F1.
- **Action :** connecté avec R2, consulter les offres à examiner, puis tenter d’accéder à cette offre ou de la publier, y compris par adresse directe.
- **Attendu :** l’offre n’apparaît pas et toute tentative est refusée. L’offre est toujours « soumise ».
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-03 — Création et soumission d’une offre

#### R-EF03-01 — Créer, modifier et soumettre une offre   (EF-03, RG-01)

- **Préalable :** T1 est connecté.
- **Action :** créer une offre avec un titre, une description, la filière F1, une durée en semaines, un lieu et un nombre de postes. Modifier son titre, puis la soumettre.
- **Attendu :** l’offre est en « brouillon » après la création. Le nouveau titre est conservé. L’offre est « soumise » après la soumission.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-04 — Examen d’une offre

#### R-EF04-01 — Publier une offre soumise   (EF-04, RG-01)

- **Préalable :** T1 a soumis une offre ciblant F1. E1 ne la voit pas encore.
- **Action :** connecté avec R1, publier l’offre.
- **Attendu :** l’offre est « publiée » et E1 la voit parmi les offres de sa filière.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF04-02 — Refuser une offre avec un motif   (EF-04)

- **Préalable :** T1 a soumis une offre ciblant F1.
- **Action :** connecté avec R1, tenter de refuser l’offre sans motif, puis la refuser avec un motif. Connecté avec T1, corriger l’offre et la soumettre à nouveau.
- **Attendu :** sans motif, le refus n’est pas enregistré et l’offre reste « soumise ». Avec un motif, elle revient en « brouillon ». Après correction, elle est de nouveau « soumise ».
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-05 — Consultation et recherche

#### R-EF05-01 — Consulter les offres publiées de sa filière   (EF-05, RG-03)

- **Préalable :** il existe une offre publiée ciblant F1, une offre publiée ciblant F2, une offre en brouillon et une offre soumise ciblant F1.
- **Action :** connecté avec E1, consulter les offres.
- **Attendu :** l’offre publiée ciblant F1 apparaît. Les trois autres n’apparaissent pas.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF05-02 — Rechercher par mot-clé et par lieu   (EF-05)

- **Préalable :** deux offres ciblant F1 sont publiées, avec des titres et des lieux différents.
- **Action :** connecté avec E1, rechercher un mot présent seulement dans le titre de la première offre. Effacer la recherche, puis rechercher le lieu de la seconde.
- **Attendu :** la première recherche affiche la première offre et pas la seconde. La recherche par lieu affiche la seconde et pas la première.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-06 — Candidature

#### R-EF06-01 — Candidater avec une lettre de motivation   (EF-06, RG-03)

- **Préalable :** une offre de T1 ciblant F1 est publiée. E1 n’y a pas candidaté.
- **Action :** connecté avec E1, candidater à cette offre avec une lettre de motivation. Connecté avec T1, consulter les candidatures reçues.
- **Attendu :** E1 voit sa candidature « soumise ». T1 voit la candidature et peut lire la lettre.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF06-02 — Pas de seconde candidature à la même offre   (EF-06)

- **Préalable :** E1 a déjà candidaté à une offre publiée de F1.
- **Action :** connecté avec E1, tenter de candidater une seconde fois à cette offre.
- **Attendu :** la seconde candidature est impossible ou refusée, et l’étudiant en comprend la raison. Il n’existe toujours qu’une candidature de E1 à cette offre.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

#### R-EF06-03 — Pas plus de cinq candidatures actives   (EF-06)

- **Préalable :** six offres ciblant F1 sont publiées. E1 a candidaté à cinq d’entre elles et ces cinq candidatures sont « soumises ».
- **Action :** connecté avec E1, tenter de candidater à la sixième offre.
- **Attendu :** la candidature est refusée, avec un message explicite. E1 a toujours cinq candidatures actives.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-07 — Traitement des candidatures

#### R-EF07-01 — Étudier, retenir et refuser des candidatures   (EF-07)

- **Préalable :** E1 a deux candidatures « soumises », sur deux offres de T1.
- **Action :** connecté avec T1, passer les deux candidatures « en étude », puis retenir la première et refuser la seconde. Connecté avec E1, consulter ses candidatures.
- **Attendu :** les deux candidatures passent « en étude », puis l’une est « retenue » et l’autre « refusée ». E1 voit les mêmes statuts que T1.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-08 — Acceptation d’un stage

#### R-EF08-01 — Accepter un stage   (EF-08, RG-01)

- **Préalable :** E1 a une candidature « retenue » sur une offre d’un seul poste, une autre candidature « soumise » et une troisième « en étude ».
- **Action :** connecté avec E1, accepter la candidature retenue. Connecté avec T1, consulter l’offre concernée.
- **Attendu :** l’application indique à E1 que le stage est accepté ou que le poste lui est attribué. Ses deux autres candidatures sont « retirées ». L’offre est « pourvue ».
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-09 — Retrait d’une candidature

#### R-EF09-01 — Retirer une candidature non retenue   (EF-09)

- **Préalable :** E1 a une candidature « soumise », une candidature « en étude » et une candidature « retenue ».
- **Action :** connecté avec E1, retirer les deux premières candidatures, puis tenter de retirer la troisième.
- **Attendu :** les deux premières sont « retirées ». Le retrait de la troisième est impossible ou refusé : elle reste « retenue ».
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

### EF-10 — Tableau de bord

#### R-EF10-01 — Consulter le tableau de bord de sa filière   (EF-10)

- **Préalable :** F1 compte au moins une offre dans chaque statut : brouillon, soumise, publiée et pourvue. E1 a accepté un stage. F2 a au moins une offre publiée.
- **Action :** compter les offres de F1 par statut, leurs candidatures, les étudiants de F1 et ceux qui ont accepté un stage, données de démonstration comprises. Connecté avec R1, consulter le tableau de bord.
- **Attendu :** le tableau de bord affiche les mêmes nombres d’offres par statut et de candidatures. Le taux de placement est égal au nombre d’étudiants de F1 ayant accepté un stage divisé par le nombre d’étudiants de F1. Les données de F2 ne sont pas comptées.
- **Résultat :** A1 [ ]   A2 [ ]   B [ ]

## 5. Couverture des exigences

| Exigence | Scénarios |
|---|---|
| EF-01 | R-EF01-01, R-EF01-02 |
| EF-02 | R-EF02-01, R-EF02-02, R-EF02-03 |
| EF-03 | R-EF03-01 |
| EF-04 | R-EF04-01, R-EF04-02 |
| EF-05 | R-EF05-01, R-EF05-02 |
| EF-06 | R-EF06-01, R-EF06-02, R-EF06-03 |
| EF-07 | R-EF07-01 |
| EF-08 | R-EF08-01 |
| EF-09 | R-EF09-01 |
| EF-10 | R-EF10-01 |
| RG-01 | R-EF03-01, R-EF04-01, R-EF08-01 |
| RG-03 | R-EF05-01, R-EF06-01 |

Exigences vérifiées autrement :

- **RG-02 (historique) :** le besoin demande de conserver l’historique, pas de l’afficher. Il est vérifié par les tests automatisés ou par lecture du code.
- **ENF-01 à ENF-03 (sécurité, qualité, démarrage) :** la grille de comparaison les mesure avec SonarQube, la revue et un essai de démarrage. Les scénarios EF-02 contrôlent aussi les droits d’accès.
- **ENF-04 (français, clavier) :** observée pendant un passage manuel, sans effet sur le score.

## 6. Synthèse des résultats

| Indicateur | A1 | A2 | B |
|---|---|---|---|
| Version testée | | | |
| Date d’exécution | | | |
| Scénarios réussis (/17) | | | |
| dont droits d’accès, EF-02 (/3) | | | |
| Échecs | | | |
| dont « non implémenté » | | | |
| Bloqués | | | |
