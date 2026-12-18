# Rapport de projet — Roomly

## 1. Ce que nous avons construit (5 lignes)
- Roomly est une appli web Spring Boot/Thymeleaf/H2 pour voir, réserver et annuler des salles de campus.
- Les utilisateurs de démo (rôle `Student` ou `Staff`) réservent sans login ; les salles `Staff-only` sont protégées côté serveur.
- La vue jour affiche chaque `Room` sur 12 `Slot`s fixes (08:00-20:00) avec état `Free`/`Booked`, nom du `Booking author` et `Purpose` optionnel.
- Les règles métier bloquent les `Double booking`s (par `Room`/`Slot` et par `User`/`Slot`), hors `Booking horizon` (J à J+30), `Slot` déjà commencé, et annulation non auteur/après début.
- Après une demande de changement (2026-12-18), le spec/ADRs/glossaire prévoient un `Multi-slot booking` (1-4 `Slot`s consécutifs, atomique) ; tickets #17-#19 implémentés selon l'historique git/issues.

## 2. Déroulé par étape (1 point positif / 1 point négatif)

| Étape | Ce qui a marché | Ce qui n'a pas marché |
|---|---|---|
| Étape 0 — Mise en place | Projet Spring Boot, skills, dépôt GitHub et CI posés rapidement (commit/CI le 2026-12-10). | Durées estimées, non chronométrées (`docs/log.md`). |
| Étape 1 — Brief, warm-up, grilling | Le warm-up a rendu visibles les décisions inventées par l'agent ; le grilling a produit des décisions explicites (22 questions session 1). | L'agent warm-up n'a posé aucune question ; quota OpenCode épuisé à Q22 puis à l'étape 4 ; fichiers grilling/spec commités plus tard (10 -> 14 déc.). |
| Étape 2 — Spec | Relecture humaine a trouvé 3 oublis (catalogue 6 salles, refus « Slot déjà commencé », limite Purpose 100) corrigés avant suite. | La spec initiale devait être corrigée après coup (pas acceptée telle quelle). |
| Étape 3 — Tickets | Découpage revu en tranches verticales (walking skeleton) après refus du découpage par couche. | 5 problèmes de tickets repérés (#2 comptage Users, #7/#8 doublon, #6 refus annulation manquants, #5 dépendance, #4 trop gros) ; #9 fermé comme doublon. |
| Étape 4 — Implémentation (#2-#8) | Chaque ticket a ajouté tests service/MockMvc et règles métier ; `mvnw verify`/tests ciblés verts selon le journal. | Quota gratuit atteint au #2 ; prototype visible sur branche ticket #2 à retirer avant PR ; vérification manuelle navigateur nécessaire (ex. action visible sur créneau passé). |
| Changement de demande (2026-12-18) | Demande tracée (`docs/change-request.md`), grilling session 2 (10 questions), ADRs 0005-0010, glossaire/spec mis à jour, tickets #17-#19 créés/fermés. | Travail du 2026-12-18 absent de `docs/log.md` (durée/sessions TODO) ; commit docs `9bb2eab` mélange docs et fichiers UI/test (`git show --name-only`). |

## 3. Métriques

| Métrique | Valeur | Source |
|---|---:|---|
| Sessions de travail notées | 16 lignes de séance + 1 ligne métriques provisoires dans le journal (8 sessions au 2026-12-15) ; séances 2026-12-18 : TODO | `docs/log.md` |
| Temps total par étape (estimé) | Étape 0: ~2h ; Étape 1: ~5h ; Étape 2: ~45 min ; Étape 3: ~2h ; Correction étapes 1-3: ~20 min ; Étape 4 (#2-#8): ~5h25 ; Changement 2026-12-18: TODO | `docs/log.md` (somme des durées par ligne) |
| Tickets total (issues GitHub) | 12 | `gh issue list --state all --limit 100` (issues #1-#9, #17-#19) |
| Tickets fermés | 11 | GitHub issues |
| Tickets ouverts | 1 (#1 spec) | GitHub issues |
| Tickets doublons | 1 (#9) | `docs/log.md`, issue #9 fermée |
| Tickets implémentation change request | 3 (#17-#19), fermés | GitHub issues / git history |
| Tests (`@Test`) | 52 | `rg "@Test" src/test/java` |
| Commits `manual:` | 0 | `git log --all --grep="^manual:"` |
| Handoffs | 0 | `docs/log.md` |
| Questions de grilling | 32 (session 1: 22 ; session 2: 10) | `docs/grilling/session-1.md`, `docs/grilling/session-2.md` |
| Problèmes rencontrés (journal) | 4 | section « Problèmes rencontrés » de `docs/log.md` |

## 4. Warm-up vs grilling

| Sujet | Warm-up (décidé sans demander) | Grilling / décisions retenues |
|---|---|---|
| Identité / rôle | Nom libre « Your name », rôle choisi par bouton radio (`STUDENT`/`STAFF`), pas d'authentification. | `User` de démo fixe sélectionné, `Role` `Student`/`Staff`, serveur résout `userId` ; prototype de confiance non sécurisé (ADR 0001). |
| Salles | 5 salles inventées, 1 salle `staffOnly` codée en dur. | Catalogue fixe de 6 `Room`s (4 ouvertes, 2 `Staff-only`), attributs nom/emplacement/capacité/badge. |
| Réservation | Durée libre, pas de plage horaire, pas de limite future, pas de `Booking horizon`, pas de `Slot` fixe. | `Slot`s fixes 1h 08:00-20:00, demi-ouverts ; `Booking horizon` J à J+30 ; défaut prochain `Slot` (ADR 0002). |
| Conflits / annulation | Chevauchement vérifié non atomiquement ; annulation par n'importe qui ; suppression sans historique. | `Double booking` interdit par contraintes DB + contrôles service ; annulation par `Booking author` avant début du `Slot` (ADR 0003). |
| Données / UI | Données seed au démarrage, H2 mémoire, UI très stylée, anglais, motif libre. | H2 mémoire conservé, UI anglaise, termes du glossaire imposés ; `Purpose` optionnel max 100 caractères (spec/ADR). |
| Change request | N/A (après warm-up). | `Multi-slot booking` : 1-4 `Slot`s consécutifs, même `Room`/date, atomique tout-ou-rien, un `Purpose` commun, annulation par `Slot` (ADRs 0005-0010). |

## 5. Ce que nous ferions différemment
- Mettre à jour `docs/log.md` à chaque séance (inclure 2026-12-18) pour éviter les métriques TODO et garder les durées/hand-offs traçables.
- Ajouter un garde-fou CI/hook pour `./mvnw verify` et séparer strictement commits docs vs code/tests (le commit docs 2026-12-18 a mélangé les deux).
- Garder les tickets petits et vérifier les dépendances avant implémentation (doublon #9, refus annulation oubliés, ticket #4 trop gros).
- Clarifier tôt les décisions sensibles (identité, annulation, `Slot`, atomicité) avant génération de code : le warm-up montre le coût des décisions inventées.
- Ne pas marquer un ticket/spec « prêt » sans preuve de test/CI jointe dans le ticket ou le journal (état CI 2026-12-18 : TODO).
