# Session 1 - Grilling

> Source: OpenCode session "Room booking page" (`ses_d9f67d7ecffeShhyS1nk3q5Af1`), directory `C:/Users/salma/Desktop/Roomly/Roomly`.
> Transcript of the locally stored, user-visible conversation: user messages and displayed OpenCode replies. Internal reasoning and tool calls/results are omitted.
> Includes grilling questions Q1-Q22 and the related closing decisions.

### Salma - 2026-12-10 17:38:53

@grill-with-docs Grill me about the plan in docs/brief.md.
Ask one question at a time and recommend an answer each time.
Do not write any application code.

### OpenCode - 2026-12-10 17:38:53

From `docs/brief.md`: students/staff need to see free rooms, book them, cancel them, and some “special” rooms must be restricted.

**Question 1 (identity & permissions):** How should Roomly identify who’s booking/cancelling in this first version? The brief needs restricted rooms and visible “who has a room,” but also says it must be easy to use.

- **A (Recommended): No login.** On booking, ask for name + role (`Student`/`Staff`). Show the booker name on the schedule. Only `Staff` can book staff-only rooms. Allow cancel from the schedule/confirmation with no password.
  - *Why:* Delivers all brief requirements with minimal friction.
  - *Tradeoff:* Not secure (someone can pick “Staff” or cancel another booking). Good enough for a campus prototype; real auth can follow.
- **B: Simple login/accounts.** Require sign-in; role comes from the account; only the owner (or staff/admin) can cancel.
  - *Why:* Solves trust/cancellation ownership properly.
  - *Tradeoff:* More scope (accounts, sessions, admin role management) and less “easy to use” for a first slice.
- **C: Name + email confirmation.** No account, but cancellation requires a matching email/link.
  - *Why:* Middle ground for cancellation ownership.
  - *Tradeoff:* Adds email/secret-token complexity without solving staff-room authorization.

My recommendation: **A** for the first plan, and explicitly note “trusted campus prototype, not secure” in the brief/ADR later. Which do you want?

### Salma - 2026-12-10 17:44:01

Option A, avec des précisions :

1. Pas de login : un sélecteur d'utilisateur parmi une liste fixe
   d'utilisateurs de démonstration (pas de texte libre), pour
   éviter les fautes de frappe sur le nom.
2. Deux rôles : Student et Staff. Staff = enseignants et personnel
   administratif. On le définit dans le glossaire.
3. Seul le Staff peut réserver une salle restreinte.
4. Annulation : seul l'auteur de la réservation peut l'annuler
   (le sélecteur d'utilisateur suffit à le vérifier).
5. On note dans un ADR : "prototype de campus de confiance, non
   sécurisé : un utilisateur peut se faire passer pour un autre."

Raison : le guide exclut les vrais comptes, mais l'identité par
sélecteur permet de tester la règle d'annulation par auteur.

### OpenCode - 2026-12-10 17:44:01

Noté pour le plan (Q1) :
- Pas de login ; sélecteur d’utilisateur parmi une liste fixe d’utilisateurs de démo (pas de saisie libre).
- Rôles : `Student` et `Staff` (`Staff` = enseignants + personnel administratif, à définir dans le glossaire).
- Seules les personnes `Staff` peuvent réserver une salle restreinte.
- Annulation : seul l’auteur peut annuler (vérifié via le sélecteur).
- ADR à prévoir : « prototype de campus de confiance, non sécurisé — un utilisateur peut se faire passer pour un autre ».

**Question 2 — Vue de disponibilité :** comment les personnes doivent-elles “voir ce qui est libre” (et qui occupe une salle) ?

- **A (Recommandé) : une seule page par jour.** On choisit une date (aujourd’hui par défaut) et éventuellement un créneau. La page affiche chaque salle avec un indicateur **Libre / Réservé** pour ce créneau, plus le planning du jour (heure, salle, nom de la personne).
  - *Pourquoi :* répond directement à “qu’est-ce qui est libre ?” et “qui a la salle ?” en un coup d’œil ; reste simple.
  - *Compromis :* pas de vue semaine/mois.
- **B : deux vues séparées** (recherche de disponibilité + planning par salle).
  - *Pourquoi :* chaque tâche est isolée.
  - *Compromis :* plus de navigation et plus de surface à construire.
- **C : calendrier hebdomadaire par salle.**
  - *Pourquoi :* vue d’ensemble riche.
  - *Compromis :* UI plus complexe, moins “facile à utiliser”, scope plus large.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:50:52

Option A, avec précisions :

1. Une page par jour, aujourd'hui par défaut, avec un sélecteur de date.
2. Créneaux fixes d'une heure (pas d'heure libre), pour simplifier
   les règles de double réservation.
3. Chaque salle affiche Libre ou Réservé pour le créneau choisi ;
   le planning du jour liste heure, salle et nom de la personne.
4. Pas de vue semaine/mois dans cette version.

Raison : le brief demande "facile à utiliser" et le périmètre du
projet est de 4 à 6 user stories ; B et C ajoutent des pages sans
répondre à un besoin supplémentaire du brief.

### OpenCode - 2026-12-10 17:50:52

Noté pour le plan (Q2) :
- Une page par jour, aujourd’hui par défaut, avec sélecteur de date.
- Créneaux fixes d’une heure.
- Chaque salle affiche **Libre / Réservé** pour le créneau choisi ; le planning du jour liste heure, salle et nom.
- Pas de vue semaine/mois.

**Question 3 — Déroulé d’une réservation :** avec des créneaux fixes et une page par jour, comment réserve-t-on ?

- **A (Recommandé) : tout se passe sur la page du jour.** On choisit l’utilisateur et le créneau en haut, puis on clique **Réserver** sur une salle libre. Retour sur la même page avec un message de confirmation ; le planning et les badges se mettent à jour. Pas de page de confirmation séparée.
  - *Pourquoi :* respecte “facile à utiliser” et la page unique par jour ; moins de navigation, moins de pages à construire.
  - *Compromis :* la confirmation est un message, pas un récapitulatif détaillé.
- **B : page du jour + formulaire de réservation séparé, puis page de confirmation.**
  - *Pourquoi :* récapitulatif clair et flux classique.
  - *Compromis :* trois étapes pour une action simple ; plus de scope.
- **C : page du jour + panneau latéral de réservation** (salle et créneau sélectionnés, détails à droite).
  - *Pourquoi :* garde le contexte tout en montrant les détails.
  - *Compromis :* UI plus riche à construire, sans besoin explicite du brief.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:53:40

Option A, avec précisions :

1. Tout sur la page du jour, retour sur la même page après réservation,
   avec un message de confirmation.
2. Une réservation = un seul créneau d'une heure par clic. Pour
   réserver plus longtemps, on réserve plusieurs créneaux (à décider
   plus tard avec la durée maximale).
3. Si le créneau est déjà pris au moment de la validation, le serveur
   refuse et la page affiche un message d'erreur clair.
4. Une salle restreinte affichée à un Student : bouton Réserver
   désactivé avec la mention "réservée au Staff", et le serveur
   refuse aussi la requête si on la forge.

Raison : cohérent avec la page unique par jour, et la règle métier
est vérifiée côté serveur, donc testable en JUnit/MockMvc.

### OpenCode - 2026-12-10 17:53:40

Noté pour le plan (Q3) :
- Tout sur la page du jour ; retour sur la même page avec un message de confirmation.
- Une réservation = un créneau d’une heure ; plusieurs clics pour plusieurs créneaux.
- Créneau déjà pris → refus serveur + message clair.
- Salle restreinte : bouton désactivé avec « réservée au Staff » pour un Student, et refus serveur même si la requête est forgée.

**Question 4 — Grille horaire :** quels créneaux fixes existe-t-il ?

- **A (Recommandé) : tous les jours, 08:00–20:00, créneaux d’une heure (12 créneaux).**
  - *Pourquoi :* pas de règle cachée “week-end fermé” ; les étudiants peuvent réserver le soir ou le week-end ; la grille reste simple.
  - *Compromis :* pas de réservation tôt le matin ou après 20:00 ; il faudra une règle plus tard si certaines salles ferment.
- **B : lundi–vendredi, 08:00–18:00 (10 créneaux).**
  - *Pourquoi :* colle aux horaires de cours classiques et limite le nombre de créneaux.
  - *Compromis :* les étudiants ne peuvent pas réserver le soir ni le week-end, ce que le brief ne demande pas explicitement.
- **C : grille configurable par salle** (certaines salles ouvertes plus tard).
  - *Pourquoi :* le plus réaliste.
  - *Compromis :* complexité de configuration et de tests pour un premier périmètre de 4 à 6 user stories.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:55:13

Option A, avec précisions :

1. Tous les jours, 08:00-20:00, 12 créneaux d'une heure, identiques
   pour toutes les salles (pas de grille par salle dans cette version).
2. Un créneau est un intervalle semi-ouvert : 08:00-09:00 se termine
   à 09:00 sans chevaucher 09:00-10:00. À définir dans le glossaire.
3. Jours fériés et fermetures exceptionnelles : hors périmètre.

Raison : pas de règle cachée sur les jours fermés, donc moins de
cas à tester ; on pourra ajouter des fermetures dans un ticket
ultérieur si besoin.

### OpenCode - 2026-12-10 17:55:14

Noté pour le plan (Q4) :
- Tous les jours, 08:00–20:00, 12 créneaux d’une heure, identiques pour toutes les salles.
- Créneau semi-ouvert : 08:00–09:00 ne chevauche pas 09:00–10:00 (terme à définir dans le glossaire).
- Jours fériés et fermetures exceptionnelles hors périmètre.

**Question 5 — Double réservation d’une même personne :** un utilisateur peut-il réserver deux salles sur le même créneau ?

- **A (Recommandé) : non.** Le serveur refuse si l’utilisateur a déjà une réservation qui chevauche ce créneau, même dans une autre salle.
  - *Pourquoi :* une personne ne peut pas être dans deux salles à la fois ; évite les réservations incohérentes et les tests ambiguës.
  - *Compromis :* une règle métier de plus à tester ; un utilisateur qui réserve “pour un collègue” devra utiliser le compte du collègue (cohérent avec le prototype de confiance).
- **B : oui, on autorise.** On ne vérifie que les conflits par salle.
  - *Pourquoi :* périmètre minimal, uniquement ce que demande le brief.
  - *Compromis :* données incohérentes possibles ; le planning peut afficher la même personne dans deux salles.
- **C : non, plus un plafond de réservations actives par utilisateur** (ex. 3 créneaux à venir).
  - *Pourquoi :* évite aussi l’accaparement.
  - *Compromis :* règle arbitraire à définir et à expliquer dans l’UI ; pas demandée par le brief.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:56:01

A

### OpenCode - 2026-12-10 17:56:01

Noté pour le plan (Q5) :
- Un utilisateur ne peut pas avoir deux réservations qui se chevauchent, même dans des salles différentes.
- Refus serveur + message clair ; règle à couvrir par des tests.

**Question 6 — Horizon de réservation :** jusqu’à quand à l’avance peut-on réserver ?

- **A (Recommandé) : de aujourd’hui à 30 jours inclus.** Le sélecteur de date est borné à cette fenêtre.
  - *Pourquoi :* évite l’accaparement de salles à des mois d’avance, reste simple à expliquer et à tester (“aujourd’hui + 30 jours”).
  - *Compromis :* impossible de planifier un événement à la fin du semestre.
- **B : 7 jours inclus.**
  - *Pourquoi :* fenêtre très courte, peu de réservations futures à stocker.
  - *Compromis :* trop restrictif pour des projets ou examens ; frustrant pour les utilisateurs.
- **C : aucune limite (toute date future).**
  - *Pourquoi :* aucune règle arbitraire à maintenir.
  - *Compromis :* sélecteur non borné, réservations très lointaines possibles, et cas limites plus nombreux.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:56:19

A

### OpenCode - 2026-12-10 17:56:19

Noté pour le plan (Q6) :
- Réservation possible d’aujourd’hui à J+30 inclus ; sélecteur de date borné.
- Hors fenêtre → refus serveur + message clair.

**Question 7 — Fenêtre d’annulation :** quand l’auteur peut-il annuler sa réservation ?

- **A (Recommandé) : tant que le créneau n’a pas commencé.** L’auteur peut annuler une réservation future, y compris plus tard dans la journée ; une fois le créneau commencé ou passé, l’annulation est refusée.
  - *Pourquoi :* libère la salle le plus longtemps possible, règle simple et facile à tester (comparaison avec l’heure de début).
  - *Compromis :* annulations de dernière minute possibles, mais c’est préférable à une salle bloquée inutilement.
- **B : à tout moment, même après le créneau.**
  - *Pourquoi :* aucune restriction à coder.
  - *Compromis :* on peut effacer l’historique de qui a occupé une salle, ce qui va contre le besoin “savoir qui a la salle”.
- **C : au plus tard X heures avant le début** (ex. 2 h).
  - *Pourquoi :* encourage les annulations anticipées.
  - *Compromis :* règle arbitraire, message d’erreur supplémentaire, et une salle reste bloquée si l’annulation est tardive.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:56:58

A

### OpenCode - 2026-12-10 17:56:58

Noté pour le plan (Q7) :
- Annulation possible uniquement avant le début du créneau.
- Seul l’auteur peut annuler ; sinon refus serveur + message clair.
- Une réservation passée ou en cours ne peut plus être annulée.

**Question 8 — Informations d’une réservation :** garde-t-on un champ “motif / objet” en plus de l’utilisateur, de la salle, de la date et du créneau ?

- **A (Recommandé) : non, on retire le motif.** Une réservation = utilisateur + salle + date + créneau.
  - *Pourquoi :* le brief demande de savoir **qui** a la salle, pas pourquoi ; réservation en un clic, moins de validations et de champs à tester.
  - *Compromis :* le planning perd le contexte (“réunion”, “révision”) ; à ajouter plus tard si un besoin apparaît.
- **B : motif optionnel.**
  - *Pourquoi :* contexte utile sans bloquer la réservation.
  - *Compromis :* un champ de plus dans l’UI ; il faut décider où le saisir sans casser le flux “un clic”.
- **C : motif obligatoire.**
  - *Pourquoi :* planning plus informatif.
  - *Compromis :* friction et validation supplémentaires pour un besoin non exprimé dans le brief.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:57:36

B

### OpenCode - 2026-12-10 17:57:36

Noté pour le plan (Q8) :
- Le motif est **optionnel**.
- Une réservation reste : utilisateur + salle + date + créneau + motif éventuel.
- Le planning continue d’afficher heure, salle et nom ; le motif pourra s’afficher en complément.

**Question 9 — Saisie du motif optionnel :** où le saisit-on, sachant que la réservation doit rester en un clic ?

- **A (Recommandé) : un champ “Motif (optionnel)” dans la barre de réservation**, à côté de l’utilisateur, de la date et du créneau. Il s’applique à la prochaine réservation, puis se vide après succès.
  - *Pourquoi :* garde le clic unique sur **Réserver** ; un seul endroit à comprendre ; pas de changement de flux.
  - *Compromis :* le motif est “global” à la page et peut être oublié ou appliqué par erreur à plusieurs réservations successives.
- **B : un mini-formulaire inline après le clic sur Réserver**, avec le motif optionnel et un bouton **Confirmer**.
  - *Pourquoi :* motif contextualisé à la salle et au créneau ; plus clair.
  - *Compromis :* deux clics au lieu d’un ; contredit la décision “un clic = une réservation”.
- **C : réserver d’abord, puis ajouter/modifier le motif depuis le planning.**
  - *Pourquoi :* flux de réservation ultra-rapide ; le motif devient une édition secondaire.
  - *Compromis :* nouvelle action d’édition à construire et à tester, avec ses propres règles d’autorisation.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:58:31

A

### OpenCode - 2026-12-10 17:58:31

Noté pour le plan (Q9) :
- Champ **Motif (optionnel)** dans la barre de réservation, à côté de l’utilisateur, de la date et du créneau.
- Appliqué à la prochaine réservation, puis vidé après succès.
- Toujours un seul clic sur **Réserver**.

**Question 10 — Utilisateurs de démonstration :** quelle liste fixe propose-t-on dans le sélecteur ?

- **A (Recommandé) : 6 utilisateurs** — 4 `Student`, 2 `Staff` (un enseignant et un membre du personnel administratif).
  - *Pourquoi :* assez pour tester les deux rôles, l’annulation par auteur et les salles restreintes, sans alourdir le sélecteur.
  - *Compromis :* noms fictifs à maintenir ; pas de vraie administration des utilisateurs.
- **B : 2 utilisateurs** — 1 `Student`, 1 `Staff`.
  - *Pourquoi :* strict minimum pour tester les règles.
  - *Compromis :* impossible de vérifier facilement qu’un autre utilisateur ne peut pas annuler, sauf en forgeant la requête.
- **C : 10+ utilisateurs** pour un rendu plus réaliste.
  - *Pourquoi :* meilleure démo.
  - *Compromis :* plus de données et de tests sans valeur métier supplémentaire.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 17:59:36

C

### OpenCode - 2026-12-10 17:59:36

Noté pour le plan (Q10) :
- Liste fixe de **10+ utilisateurs de démonstration** dans le sélecteur, avec `Student` et `Staff`.
- Pas de création/édition d’utilisateur dans cette version.

**Question 11 — Composition exacte de la liste :** combien d’utilisateurs et quelle répartition ?

- **A (Recommandé) : 12 utilisateurs — 8 `Student`, 4 `Staff`** (2 enseignants, 2 personnel administratif).
  - *Pourquoi :* dépasse le seuil de 10, donne plusieurs auteurs pour tester l’annulation, et assez de `Staff` pour les salles restreintes.
  - *Compromis :* liste fictive à maintenir ; le sélecteur reste long mais gérable.
- **B : 15 utilisateurs — 10 `Student`, 5 `Staff`.**
  - *Pourquoi :* demo plus riche.
  - *Compromis :* plus de données sans règle métier supplémentaire.
- **C : 20 utilisateurs — 14 `Student`, 6 `Staff`.**
  - *Pourquoi :* rendu proche d’un vrai campus.
  - *Compromis :* sélecteur encombrant et données de test plus lourdes.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:00:13

A

### OpenCode - 2026-12-10 18:00:13

Noté pour le plan (Q11) :
- **12 utilisateurs de démonstration** : 8 `Student`, 4 `Staff` (2 enseignants, 2 personnel administratif).
- Liste fixe, sans gestion de comptes.

**Question 12 — Langue de l’interface et du vocabulaire :** le brief est en français, mais l’application actuelle est en anglais.

- **A (Recommandé) : interface en français, code et termes du domaine en anglais.** Le glossaire fait le lien : terme canonique anglais (`Booking`, `Room`, `Student`, `Staff`) + libellé français affiché (« Réservation », « Salle », « Étudiant », « Personnel »).
  - *Pourquoi :* cohérent avec les utilisateurs et le brief ; garde un code Java idiomatique et lisible ; le glossaire reste la source unique.
  - *Compromis :* il faut traduire les libellés existants et ajuster les tests qui vérifient du texte anglais.
- **B : tout en anglais**, UI comprise, comme aujourd’hui.
  - *Pourquoi :* aucun retravail de l’existant.
  - *Compromis :* interface en anglais pour des utilisateurs francophones, alors que le brief est en français.
- **C : tout en français**, y compris les noms de classes et méthodes (`Reservation`, `Salle`, `Etudiant`).
  - *Pourquoi :* alignement total avec le glossaire français.
  - *Compromis :* mélange français/anglais dans l’écosystème Java, renommages plus lourds, conventions moins naturelles.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:01:16

B

### OpenCode - 2026-12-10 18:01:16

Noté pour le plan (Q12) :
- **Tout en anglais**, interface comprise.
- Termes du glossaire en anglais (`Booking`, `Room`, `Student`, `Staff`, `Slot`) et libellés UI en anglais.
- Pas de traduction française dans cette version.

**Question 13 — Catalogue de salles de démonstration :** combien de salles, et combien de salles restreintes ?

- **A (Recommandé) : 6 salles — 4 ouvertes à tous, 2 réservées au `Staff`.**
  - *Pourquoi :* assez de salles pour rendre la page du jour utile, deux salles restreintes pour tester la règle sans ambiguïté, et un catalogue facile à parcourir.
  - *Compromis :* un peu plus de données de démo à maintenir.
- **B : 4 salles — 3 ouvertes, 1 réservée au `Staff`.**
  - *Pourquoi :* strict minimum pour illustrer les deux cas.
  - *Compromis :* page du jour moins réaliste ; peu de choix pour l’utilisateur.
- **C : 8+ salles — 6 ouvertes, 2+ réservées au `Staff`.**
  - *Pourquoi :* rendu plus proche d’un vrai campus.
  - *Compromis :* catalogue et page du jour plus chargés, sans besoin supplémentaire du brief.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:01:38

A

### OpenCode - 2026-12-10 18:01:39

Noté pour le plan (Q13) :
- **6 salles** : 4 ouvertes à tous, 2 réservées au `Staff`.
- Catalogue fixe, défini au démarrage.

**Question 14 — Attributs affichés pour une salle :** que montre-t-on pour aider à choisir ?

- **A (Recommandé) : nom, bâtiment/étage, capacité, badge “Staff only”.** On met les équipements de côté pour cette version.
  - *Pourquoi :* informations suffisantes pour choisir et comprendre la restriction ; page du jour plus lisible avec 6 salles.
  - *Compromis :* impossible de savoir si la salle a un projecteur ou un tableau blanc.
- **B : tous les attributs existants** — nom, emplacement, capacité, équipements, badge “Staff only”.
  - *Pourquoi :* aide au choix, données déjà présentes.
  - *Compromis :* cartes plus chargées ; les équipements ne sont pas demandés par le brief.
- **C : nom et badge “Staff only” uniquement.**
  - *Pourquoi :* strict minimum, interface très épurée.
  - *Compromis :* l’utilisateur ne connaît ni la taille ni l’emplacement de la salle.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:02:15

A

### OpenCode - 2026-12-10 18:02:16

Noté pour le plan (Q14) :
- Chaque salle affiche **nom, bâtiment/étage, capacité, badge “Staff only”**.
- Les équipements sont hors périmètre pour cette version.

**Question 15 — Termes canoniques du glossaire :** quels termes doit fixer `GLOSSARY.md` pour que le code et l’UI restent cohérents ?

- **A (Recommandé) : `Room`, `Booking`, `Slot`, `User`, `Role`, `Staff-only room`.**
  - `Booking` = un `User` + une `Room` + une date + un `Slot` + un motif optionnel.
  - `Role` = `Student` ou `Staff`.
  - `User` est explicitement une **identité de démonstration, non authentifiée**.
  - *Pourquoi :* couvre toutes les règles ; noms Java naturels ; le glossaire peut préciser que `User` n’est pas un compte sécurisé.
  - *Compromis :* le mot `User` peut faire penser à un vrai compte ; il faudra la note explicite.
- **B : `Room`, `Booking`, `Slot`, `Person`, `Role`, `Restricted room`.**
  - *Pourquoi :* évite la connotation “compte authentifié” et le terme “spécial” du brief.
  - *Compromis :* `Person` est moins conventionnel dans un modèle de réservation.
- **C : garder `Room`, `Booking`, `Booker`, `BookerType`, sans notion de `Slot`.**
  - *Pourquoi :* proche du code actuel, peu de renommages.
  - *Compromis :* `Booker` chevauche `Staff`/`Student`, et l’absence de `Slot` laisse la règle “créneau d’une heure” implicite.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:03:24

A

### OpenCode - 2026-12-10 18:03:24

Noté pour le plan (Q15) :
- Glossaire : `Room`, `Booking`, `Slot`, `User`, `Role`, `Staff-only room`.
- `Booking` = `User` + `Room` + date + `Slot` + motif optionnel.
- `Role` = `Student` | `Staff` ; `User` = identité de démonstration non authentifiée.

**Question 16 — Modélisation du `Slot` :** comment représente-t-on le créneau dans le domaine et en base ?

- **A (Recommandé) : `Slot` est un objet-valeur immuable** (début/fin, toujours 1 h), avec les 12 créneaux fixes définis une seule fois. `Booking` stocke la date + l’heure de début ; la fin se déduit.
  - *Pourquoi :* une seule source de vérité pour la grille ; impossible de créer un créneau de 90 min ; puisque les créneaux sont fixes, un conflit se réduit à **même salle + même date + même heure de début** (test très simple).
  - *Compromis :* l’heure de fin n’est pas stockée ; il faut la dériver pour l’affichage et les requêtes.
- **B : `Booking` stocke `startTime` et `endTime`**, comme aujourd’hui ; `Slot` n’existe que dans l’UI.
  - *Pourquoi :* schéma classique, requêtes de chevauchement déjà en place.
  - *Compromis :* il faut valider la durée d’une heure et le semi-ouvert à plusieurs endroits ; règles plus faciles à contourner.
- **C : `Slot` devient une entité JPA** avec sa propre table.
  - *Pourquoi :* créneaux explicites et interrogeables.
  - *Compromis :* jointures et données de référence pour un gain faible, puisque la grille est fixe.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:05:39

A

### OpenCode - 2026-12-10 18:05:40

Noté pour le plan (Q16) :
- `Slot` = objet-valeur immuable de 1 h ; grille de 12 créneaux définie une seule fois.
- `Booking` stocke date + heure de début ; la fin se déduit.
- Conflit de salle = même salle + même date + même heure de début.

**Question 17 — Confiance dans la requête :** que le client envoie-t-il lors d’une réservation ou d’une annulation ?

- **A (Recommandé) : le client n’envoie que `userId`, `roomId`, `date`, `slot` (et le motif optionnel).** Le serveur recharge l’utilisateur depuis la liste fixe, en déduit le nom et le `Role`, et refuse un `userId` inconnu.
  - *Pourquoi :* même dans un prototype non sécurisé, le rôle ne doit pas venir du navigateur ; une requête forgée avec un `userId` `Student` ne peut pas se déclarer `Staff`.
  - *Compromis :* le serveur doit valider l’existence de l’utilisateur à chaque action.
- **B : le client envoie `userId` + `role`.**
  - *Pourquoi :* simple, le rôle est déjà dans le formulaire.
  - *Compromis :* il suffit de modifier la requête pour réserver une salle `Staff` ; la règle “serveur refuse une requête forgée” ne tient pas.
- **C : le client envoie le nom et le rôle en texte libre.**
  - *Pourquoi :* aucun référentiel à maintenir.
  - *Compromis :* contredit la décision Q1 (liste fixe) et réintroduit les fautes de frappe.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:07:32

A

### OpenCode - 2026-12-10 18:07:32

Noté pour le plan (Q17) :
- Le client envoie uniquement `userId`, `roomId`, `date`, `slot` et le motif optionnel.
- Le serveur recharge le `User`, déduit `Role` et nom, et refuse un `userId` inconnu.
- Aucun rôle fourni par le navigateur n’est accepté.

**Question 18 — État par défaut de la page du jour :** quel créneau est sélectionné à l’ouverture ?

- **A (Recommandé) : le prochain créneau à venir aujourd’hui** (celui qui commence après l’heure actuelle). Si aucun ne reste aujourd’hui (après 20:00), on ouvre sur **demain 08:00**.
  - *Pourquoi :* l’utilisateur voit immédiatement un créneau réservable, jamais un créneau passé ; cohérent avec “aujourd’hui par défaut”.
  - *Compromis :* la page dépend de l’heure courante ; les tests devront contrôler l’horloge pour être déterministes.
- **B : toujours aujourd’hui, 08:00.**
  - *Pourquoi :* état prévisible et tests triviaux.
  - *Compromis :* en après-midi, la page s’ouvre sur un créneau passé et un bouton inutilisable ; mauvaise première impression.
- **C : le premier créneau libre aujourd’hui, toutes salles confondues.**
  - *Pourquoi :* met en avant une possibilité de réservation.
  - *Compromis :* dépend des données et rend le comportement moins prévisible ; nécessite une requête supplémentaire.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:10:17

A

### OpenCode - 2026-12-10 18:10:17

Noté pour le plan (Q18) :
- À l’ouverture : prochain créneau à venir aujourd’hui ; après 20:00, demain 08:00.
- Le sélecteur de date reste borné à aujourd’hui → J+30.

**Question 19 — Persistance :** les réservations doivent-elles survivre à un redémarrage de l’application ?

- **A (Recommandé) : non, garder H2 en mémoire.** Salles, utilisateurs de démo et réservations sont recréés à chaque démarrage ; les données de réservation repartent à zéro.
  - *Pourquoi :* adapté à un prototype de démonstration ; tests isolés et reproductibles ; pas de fichiers de données ni de migrations à gérer.
  - *Compromis :* un redémarrage efface les réservations ; inutilisable pour un vrai usage sans changer la configuration.
- **B : oui, base H2 sur fichier.** Les réservations sont conservées entre les redémarrages.
  - *Pourquoi :* la démo se comporte comme une vraie application.
  - *Compromis :* données de test persistantes, nettoyage manuel, et questions de migration dès que le schéma change.
- **C : base externe** (PostgreSQL, etc.).
  - *Pourquoi :* proche de la production.
  - *Compromis :* infrastructure et configuration hors périmètre pour 4 à 6 user stories.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:11:00

A

### OpenCode - 2026-12-10 18:11:00

Noté pour le plan (Q19) :
- H2 en mémoire ; salles, utilisateurs et réservations recréés au démarrage.
- Les réservations sont perdues à l’arrêt de l’application (acceptable pour la démo).

**Question 20 — Garantie anti-double réservation :** comment empêcher deux réservations simultanées sur le même créneau ?

- **A (Recommandé) : contraintes d’unicité en base + vérification serveur.**
  - `(room_id, date, start_time)` unique → jamais deux réservations dans la même salle au même créneau.
  - `(user_id, date, start_time)` unique → jamais deux salles pour le même utilisateur au même créneau.
  - Le service pré-vérifie pour renvoyer un message clair ; une violation de contrainte (course entre deux clics) est aussi traduite en message lisible.
  - *Pourquoi :* la base garantit la règle même en cas de requêtes concurrentes ; le brief insiste sur les doubles réservations.
  - *Compromis :* deux contraintes à créer et à couvrir par des tests ; il faut gérer l’exception de duplication.
- **B : vérification serveur uniquement.**
  - *Pourquoi :* plus simple, suffisant pour une démo séquentielle.
  - *Compromis :* deux requêtes simultanées peuvent toutes deux passer la vérification et créer un doublon.
- **C : verrou pessimiste ou transaction sérialisée.**
  - *Pourquoi :* protège aussi les règles plus complexes.
  - *Compromis :* complexité et risque de contention inutiles pour des créneaux fixes.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:11:14

A

### OpenCode - 2026-12-10 18:11:14

Noté pour le plan (Q20) :
- Contraintes d’unicité : `(room_id, date, start_time)` et `(user_id, date, start_time)`.
- Pré-vérification serveur pour les messages clairs + traduction des violations de contrainte en erreur lisible.
- La base garantit l’anti-double-réservation même en cas de requêtes concurrentes.

**Question 21 — Découpage en user stories :** je propose de garder **4 user stories** et de traiter les règles transverses en critères d’acceptation, plutôt que d’en faire des stories séparées.

- **A (Recommandé) : 4 stories**
  1. **Voir la disponibilité du jour** : choisir une date et un créneau, voir chaque salle `Free`/`Booked`, et le planning (heure, salle, nom, motif éventuel).
  2. **Réserver une salle libre** : sélectionner un utilisateur de démo, un créneau, un motif optionnel, cliquer **Book**, revenir sur la page avec un message de succès.
  3. **Réserver une salle restreinte** : un `Student` voit le bouton désactivé et « Staff only » ; un `Staff` peut réserver ; le serveur refuse toute requête forgée.
  4. **Annuler sa réservation** : seul l’auteur peut annuler, uniquement avant le début du créneau ; la salle redevient `Free`.
  - *Critères transverses :* grille 08:00–20:00, horizon J+30, anti-double-réservation salle + utilisateur, créneau semi-ouvert.
  - *Pourquoi :* reste dans la fourchette 4–6, chaque story a une valeur utilisateur claire, et les règles système ne deviennent pas des stories artificielles.
  - *Compromis :* beaucoup de critères d’acceptation à vérifier par story ; il faudra être discipliné sur les tests.
- **B : 5 stories**, en ajoutant « ajouter un motif optionnel » comme story séparée.
  - *Pourquoi :* chaque petite fonctionnalité est visible.
  - *Compromis :* story trop fine, dépendante de la story “réserver”.
- **C : 6 stories**, en ajoutant aussi « gérer les erreurs de validation » comme story.
  - *Pourquoi :* met l’accent sur l’expérience d’erreur.
  - *Compromis :* les erreurs sont des critères d’acceptation, pas une valeur métier autonome ; scope artificiellement gonflé.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:11:51

C

### OpenCode - 2026-12-10 18:11:51

Noté pour le plan (Q21) :
- **6 user stories** :
  1. Voir la disponibilité du jour.
  2. Réserver une salle libre.
  3. Réserver une salle restreinte (`Staff only`).
  4. Annuler sa propre réservation.
  5. Ajouter un motif optionnel à une réservation.
  6. Recevoir un retour clair en cas de refus.

**Question 22 — Périmètre de la story “erreurs” :** quels refus doivent être couverts par un message clair sur la page ?

- **A (Recommandé) : tous les refus côté serveur.**
  - Réservation : salle déjà prise, utilisateur déjà occupé sur ce créneau, salle `Staff only` pour un `Student`, utilisateur inconnu, salle inconnue, créneau invalide, date passée ou hors J+30.
  - Annulation : réservation inconnue, utilisateur différent de l’auteur, créneau déjà commencé.
  - Violation d’unicité due à une course → même message lisible.
  - La page reste sur la date/créneau sélectionnés, avec le message et sans perte de sélection.
  - *Pourquoi :* rend la story testable et évite les erreurs silencieuses ou les pages blanches ; couvre exactement les règles décidées.
  - *Compromis :* beaucoup de cas à tester, mais chacun correspond à une règle métier déjà validée.
- **B : seulement les conflits de réservation et la restriction `Staff`.**
  - *Pourquoi :* couvre les cas les plus fréquents.
  - *Compromis :* les autres refus risquent d’afficher une erreur technique ou un 404 peu compréhensible.
- **C : un message générique “Action impossible” pour tous les refus.**
  - *Pourquoi :* un seul cas à implémenter.
  - *Compromis :* l’utilisateur ne sait pas quoi corriger ; contredit “facile à utiliser”.

Ma recommandation : **A**. Tu choisis A, B ou C ?

### Salma - 2026-12-10 18:14:25

A

### Salma - 2026-12-10 18:14:50

A

### Salma - 2026-12-14 21:05:18

Stop asking questions for now. Using all decisions made so far in this session:
1. Create GLOSSARY.md with every domain term (at least 10: Room, Booking,
   Slot, User, Role, Student, Staff, Staff-only room, Free, Booked, booking
   horizon, double booking...). One definition per term.
2. Create at least 3 ADRs (identity without login, fixed 1-hour slot grid,
   unique constraints against double booking, in-memory H2...).
3. Do not write any application code.
