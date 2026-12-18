# Warm-up : « Build a page to book a room »

> Prompt unique, sans aucune précision, dans une session vierge d'OpenCode.
> Branche jetable `warmup` (commit `230056f`), supprimée après observation.
> Décision : ne pas conserver cette branche ; la documentation utile a été copiée sur `main`.

## Ce que l'agent a construit
Une appli « Roomly » en Spring Boot 21 + Thymeleaf + Spring Data JPA + H2,
organisée par fonctionnalité (`room`, `booking`). 20 fichiers, environ 2 400 lignes
ajoutées : entités `Room` et `Booking`, `BookingService`, `BookingController`,
`BookingForm`, 3 exceptions, un initialiseur de données, 2 pages Thymeleaf,
1 051 lignes de CSS et 2 classes de tests (`BookingServiceTests`,
`BookingControllerTests`). Il a aussi créé un `AGENTS.md`.

## Décisions prises sans me demander
| Sujet | Décision de l'agent |
|---|---|
| Nom du produit | « Roomly » (inventé) |
| Salles | 5 salles fictives codées en dur (Aurora Hall, Cedar Room, Horizon Lab, Maple Den, Senate Boardroom), chargées au démarrage par `RoomDataInitializer` |
| Salle spéciale | Une seule, « Senate Boardroom », drapeau `staffOnly` |
| Rôles | 2 types, `STUDENT` et `STAFF` (enum `BookerType`), choisis par un simple bouton radio |
| Identification | Aucune authentification : champ « Your name » en texte libre (max 80 caractères) |
| Définition de « Staff » | Jamais définie : c'est la valeur choisie dans le formulaire |
| Durée maximale | **Aucune limite** (seulement fin > début) |
| Horaires autorisés | **Aucune plage** : 03:00 ou 23:59 sont possibles |
| Réservation dans le passé | Refusée (date avant aujourd'hui, ou créneau déjà terminé aujourd'hui) |
| Réservation lointaine | **Aucune limite** (dans 10 ans accepté) |
| Doubles réservations | Bloquées par chevauchement strict : deux créneaux qui se touchent (10:00-11:00 et 11:00-12:00) sont autorisés |
| Validation | Instantanée, sans approbation |
| Annulation | Un bouton « Cancel » dans le planning du jour et sur la page de confirmation. Elle **supprime** la réservation (pas d'historique) |
| Qui peut annuler | **N'importe qui** : aucun contrôle d'identité |
| Champs de réservation | Salle, date, début, fin, nom, motif (max 280 caractères) |
| Pas de saisie | 15 minutes (`step="900"`), valeurs par défaut 09:00-10:00 et date du jour |
| Stockage | H2 (base en mémoire par défaut) : les données disparaissent à chaque redémarrage |
| Langue | Anglais |
| Design | Interface très soignée (cartes, chips, thème vert/crème), alors que le guide place le design hors périmètre |

## Questions que l'agent n'a PAS posées
Aucune question n'a été posée. Il n'a pas demandé :
- qui est « personnel » (staff) et comment le vérifier ;
- combien de temps une réservation peut durer ;
- quelles salles sont « spéciales » et pourquoi ;
- si on peut réserver à l'avance sans limite, ou de nuit ;
- qui a le droit d'annuler une réservation ;
- si une réservation peut être répétée (hebdomadaire) ou modifiée.

## Surprises / problèmes
- **Règle « Staff only » contournable** : le rôle vient d'un bouton du formulaire.
  Un étudiant peut cliquer sur « Staff » et réserver la salle réservée au personnel.
  La règle existe dans le code mais ne protège rien.
- **Annulation sans contrôle** : n'importe qui peut annuler la réservation de quelqu'un d'autre.
- **Pas de glossaire** : `AGENTS.md` demande d'utiliser `GLOSSARY.md`, qui n'existe pas
  à ce stade. Les termes (« Staff », « Booker », « Room ») sont ceux de l'agent.
- **Vérification de disponibilité non atomique** : le service vérifie le chevauchement
  puis enregistre, sans verrou. Deux requêtes simultanées pourraient créer un doublon
  (à confirmer dans l'entité `Booking`).
- **Textes d'interface** : le formulaire annonce « Free cancellation — just let the room go »,
  ce qui est ambigu (l'annulation passe en réalité par le bouton Cancel).

## Constat
L'application a l'air complète et professionnelle, mais **toutes les règles métier
ont été inventées par l'agent**, sans que j'aie pris une seule décision. Le grilling
doit les remplacer par des décisions explicites (durée max, définition de Staff,
fenêtre de réservation, qui peut annuler) consignées dans `GLOSSARY.md` et les ADRs.