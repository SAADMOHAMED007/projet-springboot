# Requêtes métier AutoLoc (keyword + JPQL)

Ce document présente les requêtes demandées, leur implémentation dans les repositories, leur exposition REST et les preuves de test réalisées avec **Swagger UI**.

## 1. Démarrage de l'application

L'application peut être lancée sans MySQL grâce au profil `demo` (base H2 en mémoire) :

```bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

- API : `http://localhost:8081/api`
- Swagger UI : `http://localhost:8081/api/swagger-ui/index.html`
- Console H2 : `http://localhost:8081/api/h2-console`

Le profil `demo` active `tn.esprit.tpfoyer.config.DemoDataInitializer`, qui insère deux agences, cinq véhicules, trois clients, sept réservations et cinq contrats. Les dates sont calculées à partir de la date du jour afin que les requêtes de démonstration renvoient toujours des résultats.

Jeu de données principal :

| Agence | Ville | Véhicules |
|---|---|---|
| AutoLoc Tunis Centre | Tunis | TU-123-AB (CITADINE), TU-456-CD (SUV), TU-789-EF (BERLINE), TU-999-GH (SUV) |
| AutoLoc Sousse Marina | Sousse | SO-111-SO (SUV) |

| Client | Réservations | Contrats |
|---|---|---|
| Ben Ali Ahmed | 3 (dont 2 sur TU-456-CD) | 600,00 et 240,00 |
| Trabelsi Sarah | 2 | 300,00 |
| Mansour Youssef | 2 | 160,00 et 420,00 |

## 2. Requêtes keyword (Spring Data dérivées)

### 2.1. Contrats d'un client par nom et prénom

`IContratRepository`

```java
List<Contrat> findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCaseOrderByDateSignatureDesc(
        String nom, String prenom);
```

Exposée par `GET /contrats/par-client?nom=Ben Ali&prenom=Ahmed`.

![Requête 1 - Contrats d'un client](captures/requete-1-contrats-client.jpeg)

### 2.2. Réservations d'un client pour un véhicule entre deux dates

`IReservationRepository` — tri par date de fin décroissante :

```java
List<Reservation> findByClient_NomIgnoreCaseAndClient_PrenomIgnoreCaseAndVehicule_ImmatriculationIgnoreCaseAndDateFinBetweenOrderByDateFinDesc(
        String nom, String prenom, String immatriculation, LocalDate dateDebut, LocalDate dateFin);
```

Exposée par :

```text
GET /reservations/recherche?nom=Ben Ali&prenom=Ahmed&immatriculation=TU-456-CD
                            &dateDebut=2026-12-01&dateFin=2027-01-31
```

La réponse contient les réservations `idReservation=7` (fin 2027-01-01) puis `idReservation=1` (fin 2026-12-18), ce qui prouve le tri décroissant.

![Requête 2 - Réservations client/véhicule](captures/requete-2-reservations-client-vehicule.jpeg)

### 2.3. Agences ayant un contrat supérieur à un montant

`IAgenceRepository` :

```java
List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);
```

Exposée par `GET /agences/avec-contrat-superieur?montant=500`.

Avec le jeu de démonstration, seule l'agence de Tunis possède un contrat supérieur à 500 (contrat de 600,00).

![Requête 3 - Agences avec contrat supérieur](captures/requete-3-agences-contrat-superieur.jpeg)

## 3. Requêtes JPQL (`@Query`)

### 3.1. Véhicules disponibles pour une ville, une catégorie et une période

`IVehiculeRepository` — exclusion des réservations non annulées qui chevauchent la période :

```java
@Query("""
        select v
        from Vehicule v
        where lower(v.agence.ville) = lower(:ville)
          and v.categorie = :categorie
          and v.statut <> :statutMaintenance
          and not exists (
              select r
              from Reservation r
              where r.vehicule = v
                and r.statut <> :statutAnnulee
                and r.dateDebut <= :dateFin
                and r.dateFin >= :dateDebut
          )
        order by v.tarifJournalier asc, v.idVehicule asc
        """)
List<Vehicule> findVehiculesDisponibles(
        @Param("ville") String ville,
        @Param("categorie") CategorieVehicule categorie,
        @Param("dateDebut") LocalDate dateDebut,
        @Param("dateFin") LocalDate dateFin,
        @Param("statutMaintenance") StatutVehicule statutMaintenance,
        @Param("statutAnnulee") StatutReservation statutAnnulee);
```

Deux périodes `[d1, f1]` et `[d2, f2]` se chevauchent si `d1 <= f2` et `f1 >= d2`.
Les véhicules en maintenance et les réservations annulées sont ignorés.

Exposée par :

```text
GET /vehicules/disponibles?ville=Tunis&categorie=SUV
                           &dateDebut=2026-12-16&dateFin=2026-12-17
```

`TU-456-CD` est exclu car réservé du 2026-12-15 au 2026-12-18 ; `TU-999-GH` est retourné.

![Requête 4 - Véhicules disponibles](captures/requete-4-vehicules-disponibles.jpeg)

### 3.2. Chiffre d'affaires par agence

`IContratRepository` — projection `ChiffreAffairesAgenceProjection` :

```java
@Query("""
        select c.reservation.vehicule.agence.idAgence as idAgence,
               c.reservation.vehicule.agence.nom as nomAgence,
               sum(c.montantTotal) as chiffreAffaires
        from Contrat c
        where c.reservation is not null
          and c.reservation.vehicule is not null
          and c.reservation.vehicule.agence is not null
        group by c.reservation.vehicule.agence.idAgence, c.reservation.vehicule.agence.nom
        order by sum(c.montantTotal) desc
        """)
List<ChiffreAffairesAgenceProjection> chiffreAffairesParAgence();
```

Exposée par `GET /contrats/chiffre-affaires-par-agence`.

Résultat du jeu de démonstration : Tunis = 1 300,00 (600 + 240 + 300 + 160) et Sousse = 420,00.

![Requête 5 - Chiffre d'affaires par agence](captures/requete-5-ca-par-agence.jpeg)

### 3.3. Contrats arrivant à échéance sous N heures

`IContratRepository` :

```java
@Query("""
        select c
        from Contrat c
        where c.reservation is not null
          and c.reservation.dateFin >= :dateDebut
          and c.reservation.dateFin <= :dateLimite
        order by c.reservation.dateFin asc, c.idContrat asc
        """)
List<Contrat> findContratsArrivantAEcheance(
        @Param("dateDebut") LocalDate dateDebut,
        @Param("dateLimite") LocalDate dateLimite);
```

Le service calcule les bornes à partir du nombre d'heures demandé :

```java
LocalDateTime maintenant = LocalDateTime.now();
LocalDate aujourdHui = maintenant.toLocalDate();
LocalDate dateLimite = maintenant.plusHours(heures).toLocalDate();
```

`Reservation.dateFin` étant une `LocalDate`, la borne haute est la date calendaire atteinte après `N` heures : tous les contrats dont la réservation se termine ce jour-là sont inclus. Le nombre d'heures doit être strictement positif.

Exposée par `GET /contrats/echeance?heures=48` (`48` par défaut).

![Requête 6 - Contrats à échéance](captures/requete-6-contrats-echeance.jpeg)

### 3.4. Top 5 des clients par nombre de réservations

`IClientRepository` — projection `TopClientProjection` + `Pageable` :

```java
@Query("""
        select c.idClient as idClient,
               c.nom as nom,
               c.prenom as prenom,
               count(r) as nombreReservations
        from Client c
        join c.reservations r
        group by c.idClient, c.nom, c.prenom
        order by count(r) desc, c.idClient asc
        """)
List<TopClientProjection> findClientsClassesParReservations(Pageable pageable);
```

Le service applique la limite : `PageRequest.of(0, 5)`.

Exposée par `GET /clients/top5`.

Résultat : Ahmed Ben Ali (3 réservations), Sarah Trabelsi (2), Youssef Mansour (2).

![Requête 7 - Top 5 clients](captures/requete-7-top5-clients.jpeg)

## 4. Récapitulatif des endpoints

| # | Type | Endpoint | Paramètres |
|---|---|---|---|
| 1 | Keyword | `GET /contrats/par-client` | `nom`, `prenom` |
| 2 | Keyword | `GET /reservations/recherche` | `nom`, `prenom`, `immatriculation`, `dateDebut`, `dateFin` |
| 3 | Keyword | `GET /agences/avec-contrat-superieur` | `montant` |
| 4 | JPQL | `GET /vehicules/disponibles` | `ville`, `categorie`, `dateDebut`, `dateFin` |
| 5 | JPQL | `GET /contrats/chiffre-affaires-par-agence` | — |
| 6 | JPQL | `GET /contrats/echeance` | `heures` (défaut 48) |
| 7 | JPQL | `GET /clients/top5` | — |

## 5. Tester avec Postman

Une collection prête à importer est fournie :

`postman/AutoLoc-Requetes-Metier.postman_collection.json`

1. Dans Postman : **Import** → sélectionner le fichier.
2. Vérifier la variable `baseUrl` = `http://localhost:8081/api`.
3. Lancer l'application avec le profil `demo`.
4. Exécuter les 7 requêtes de la collection.

## 6. Vérification par les tests

```bash
.\mvnw.cmd test
```

Les tests unitaires des schedulers passent (2 tests, 0 échec). Le profil `demo` permet également de démarrer l'application sans MySQL pour les tests manuels via Swagger.
