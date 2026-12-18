# Journal de bord

Agents utilisés : OpenCode pour les étapes en OpenCode ; GitHub Copilot (Copilot SDK dans VS Code)
pour les implémentations documentées comme Copilot.
Modèles utilisés : les modèles OpenCode ci-dessus sont Big Pickle (gratuit),
Flint 1.1 Free et DeepSeek V4.1 Flash 1214 Free ; les modèles Copilot ne sont pas
consignés dans ce journal.
Remarque : les durées sont estimées (non chronométrées), déduites des heures de commit Git
et des heures affichées par OpenCode.

## Séances

Date | Qui | Étape ou ticket | Durée (estimée) | Ce qui s'est passé / mal passé
-----|-----|-----------------|-----------------|--------------------------------
2026-12-10 | moi | Étape 0 : outils, dépôt GitHub, projet Spring Boot, skills, CI | ~2h | Premier commit 14:31, CI 14:36 ; installation de plusieurs outils, aucun blocage majeur noté
2026-12-10 | Salma + OpenCode | Étape 1 : brief + warm-up | ~1h30 | Brief commité à 16:11 ; OpenCode a construit « Roomly » sans poser une seule question ; code gardé sur la branche `warmup`, non fusionnée
2026-12-10 | Salma + OpenCode | Étape 1 : grilling Q1 à Q22 (@grill-with-docs) | ~2h30 | Quota gratuit épuisé à la Q22 ; GLOSSARY.md et ADRs pas encore écrits sur disque
2026-12-14 | moi | Étape 1 : glossaire, 3 ADRs, preuves (grilling, warm-up) | ~1h | Commit à 21:08 ; session précédente reprise avec `opencode --continue`
2026-12-14 | moi | Étape 2 : spec (issue #1) | ~45 min | Relecture : 3 oublis repérés (catalogue de 6 salles, refus « Slot déjà commencé », limite du Purpose), corrigés via l'agent
2026-12-15 | moi | Étape 3 : tickets #2 à #9 | ~1h (dont ~33 min d'agent) | Tickets d'abord découpés par couche ; je les ai fait réviser en tranches verticales
2026-12-15 | moi | Étape 3 : relecture et corrections des tickets | ~1h | Commit à 21:09 ; 5 problèmes repérés (voir plus bas) ; #9 fermé comme doublon
2026-12-15 | moi | Étape 4 : ticket #2 (walking skeleton), tentative | ~30 min | Quota gratuit atteint (reset 23:19) ; changer de modèle n'aide pas ; reprise après réinitialisation
2026-12-15 | moi | Correction des étapes 1 à 3 | ~20 min | Ajout de la spécification locale, de l'ADR de conclusion du prototype et précision des tickets ; aucune fonctionnalité d'application ajoutée
2026-12-15 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #2 walking skeleton | ~30 min | Ajout des 6 Rooms, 4 Users, le BookingService, la page `/day`, le seeding H2 et 3 tests MockMvc/service ; `mvnw test` vert
2026-12-15 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #3 day view | ~35 min | Test rouge confirmé pour l'attribut `availability`, puis ajout des 12 Slots, des vues Room×Slot, du créneau/début par défaut pilotés par `Clock`, des données Booked et 9 tests au total ; `mvnw verify` vert
2026-12-16 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #4 booking | ~1h | Test de service et MockMvc d'abord rouge ; ajout de création en H2, Purpose limité à 100 caractères, formulaire et message de résultat. Test manuel navigateur a révélé l'action visible sur un créneau passé ; celle-ci est désormais masquée et testée. `mvnw verify` et réservation via navigateur validés.
2026-12-16 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #5 Staff-only | ~45 min | Tests service et MockMvc d'abord rouges ; étudiants refusés côté service même sur requête forgée, staff autorisé, action désactivée sur la page. `mvnw verify` (18 tests) et vérification navigateur validés.
2026-12-16 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #6 cancellation | ~45 min | Tests rouge pour l'absence de cancelBooking ; implémentation suppression, vérification auteur et heure, action web et feedback. `mvnw verify` vert avec 23 tests ; réservation puis annulation manuelles validées dans le navigateur.
2026-12-16 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #7 refus | ~45 min | Tests service et MockMvc d'abord rouges sur identifiants absents et champs manquants/mal formés ; refus explicites pour les sélections invalides et tests de non-création couvrant les règles restantes. Vérification ciblée `BookingRefusalTests` verte (12 tests).
2026-12-16 | GitHub Copilot (Copilot SDK dans VS Code) | Étape 4 : ticket #8 concurrence | ~45 min | Tests rouge sur l'exception DB brute en course simultanée ; traduction ciblée des deux contraintes d'unicité en refus lisible, contrôle des deux contraintes H2, test concurrent synchronisé et feedback MockMvc. Tests ciblés verts (15 tests).

## Décisions que j'ai prises (mon avis, pas celui de l'agent)

- Q21 : l'agent recommandait 4 user stories, j'en ai choisi 6 pour que le motif (Purpose)
  et le retour d'erreur clair aient chacun leur story.
- Warm-up conservé sur une branche séparée, jamais fusionné dans main.
- Spec : j'ai demandé d'ajouter le catalogue de 6 salles, le refus « Slot déjà commencé »
  et la limite de 100 caractères pour le Purpose.
- Tickets : j'ai refusé le découpage par couche ; le ticket #2 est devenu un walking skeleton.
- Spec et tickets corrigés à la main ou par l'agent après ma relecture, pas acceptés tels quels.

## Problèmes rencontrés

- Quota gratuit OpenCode épuisé deux fois (Q22, puis étape 4). Solution : attendre la
  réinitialisation ou connecter un autre fournisseur avec /connect.
- Tickets : #2 disait « 2 Users » pour 4 ; #7 doublonnait #8 ; #6 oubliait 3 refus
  d'annulation ; #5 n'était pas bloqué par #4 ; #4 est un gros ticket.
- Code du prototype (PrototypeRoomSlotsController) visible sur la branche du ticket #2 :
  à retirer avant la pull request.
- Grilling fait le 10 décembre, mais fichiers commités seulement le 14 (quota épuisé).

## Métriques provisoires (au 2026-12-15)

- Sessions de travail notées : 8
- Temps total estimé : ~10h (étapes 0 à 3)
- Questions de grilling : 22
- User stories : 6
- Tickets : 8 créés (#2 à #9), 1 fermé comme doublon (#9)
- Commits « manual: » : 0 pour l'instant
- Handoffs : 0