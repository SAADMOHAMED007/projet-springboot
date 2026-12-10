# Vérification des services planifiés (TP)

Vérification effectuée le 02/12/2026 — les deux étapes sont **résolues** et les tests passent.

| Étape | Statut | Preuve |
|---|---|---|
| 1. Contrats arrivant à échéance sous 48 h, chaque jour à 7 h | ✅ Résolu | Capture 1 + test |
| 2. Véhicule remis à DISPONIBLE et réservation terminée, chaque jour à 1 h | ✅ Résolu | Capture 2 + test |

## Étape 1 — Contrats à échéance sous 48 h

- **Fichier** : `src/main/java/tn/esprit/tpfoyer/service/scheduler/ContratSchedulerService.java`
- **Cron** : `0 0 7 * * *` → tous les jours à **07 h 00** (zone `Europe/Paris`).
- **Traitement** : recherche des contrats **valides** dont la réservation se termine entre aujourd'hui et J+2, puis journalisation de chaque contrat concerné.
- **Activation** : `@EnableScheduling` est bien présent sur `TpFoyerApplication`.

![Capture 1 - Contrats à échéance](captures/capture-1-contrat-7h.png)

## Étape 2 — Libération du véhicule et clôture de la location

- **Fichier** : `src/main/java/tn/esprit/tpfoyer/service/scheduler/VehiculeSchedulerService.java`
- **Cron** : `0 0 1 * * *` → tous les jours à **01 h 00** (zone `Europe/Paris`).
- **Traitement** : les réservations `CONFIRMEE` dont la date de fin est échue passent à `StatutReservation.TERMINEE`, et leur véhicule passe à `StatutVehicule.DISPONIBLE`. La méthode est `@Transactional`.

![Capture 2 - Libération des véhicules](captures/capture-2-vehicule-1h.png)

## Preuve d'exécution des tests

Commande exécutée :

```bash
.\mvnw.cmd -Dtest=SchedulerServiceTest test
```

Résultat : **2 tests, 0 échec — BUILD SUCCESS**.

![Capture 3 - Tests unitaires](captures/capture-3-tests.png)

## Remarque

Le cron `0 0 7 * * *` s'exécute **tous les jours, week-end inclus**. Si le besoin est strictement du lundi au vendredi, remplacer par `0 0 7 * * MON-FRI`. La zone est actuellement `Europe/Paris` ; pour l'heure locale tunisienne, utiliser `Africa/Tunis`.
