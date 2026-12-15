# Session de grilling n°1

- Date : 2026-12-10 (reprise : 2026-12-14)
- Skill : @grill-with-docs
- Agent / modèle : OpenCode, Big Pickle (modèle gratuit)
- Product owner : moi
- Questions posées : 22
- Fin de session : quota gratuit épuisé à la Q22

## Résumé des décisions

| Q | Sujet | Réponse choisie |
|---|-------|-----------------|
| 1 | Identité | A : pas de login, sélecteur d'utilisateurs de démo (ADR-0001) |
| 2 | Vue de disponibilité | A : une page par jour (À COMPLÉTER : ta réponse exacte) |
| 3 | Parcours de réservation | A : tout sur la page du jour, message de confirmation |
| 4 | Grille horaire | A : 08:00-20:00, 12 créneaux d'1 h (ADR-0002) |
| 5-12 | À COMPLÉTER | À COMPLÉTER (relis la conversation) |
| 13 | Catalogue de salles | 6 salles fixes : 4 ouvertes à tous, 2 Staff-only |
| 14 | Attributs d'une salle | A : nom, bâtiment/étage, capacité, badge Staff only |
| 15 | Glossaire | A : Room, Booking, Slot, User, Role, Staff-only room |
| 16 | Modélisation du Slot | A : objet-valeur immuable d'1 h |
| 17 | Confiance dans la requête | A : le client envoie userId, le serveur déduit le Role |
| 18 | Créneau par défaut | A : prochain créneau à venir, sinon demain 08:00 |
| 19 | Persistance | A : H2 en mémoire |
| 20 | Anti-double réservation | A : contraintes d'unicité en base + pré-vérification |
| 21 | User stories | C : 6 stories (j'ai choisi C, pas la recommandation A) |
| 22 | Erreurs | A : tous les refus côté serveur |

## Moments où je me suis écarté de l'agent
- Q21 : l'agent recommandait 4 stories, j'en ai voulu 6. (À COMPLÉTER : pourquoi)
- À COMPLÉTER : d'autres cas, s'il y en a

## Conversation brute

(colle ici l'export ou le texte copié du terminal)