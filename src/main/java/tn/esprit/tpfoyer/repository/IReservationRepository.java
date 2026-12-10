package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpfoyer.domain.Reservation;
import tn.esprit.tpfoyer.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByStatutAndDateFinLessThanEqual(StatutReservation statut, LocalDate dateFin);

    /**
     * Requête keyword : réservations d'un client (nom + prénom) pour un véhicule donné,
     * dont la date de fin est comprise entre deux dates, triées par date de fin décroissante.
     */
    List<Reservation> findByClient_NomIgnoreCaseAndClient_PrenomIgnoreCaseAndVehicule_ImmatriculationIgnoreCaseAndDateFinBetweenOrderByDateFinDesc(
            @Param("nom") String nom,
            @Param("prenom") String prenom,
            @Param("immatriculation") String immatriculation,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}
