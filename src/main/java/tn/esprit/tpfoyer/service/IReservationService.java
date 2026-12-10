package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.web.dto.ReservationRequest;
import tn.esprit.tpfoyer.web.dto.ReservationResponseDTO;
import tn.esprit.tpfoyer.web.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService extends CrudService<ReservationRequest, ReservationResponseDTO> {

    /**
     * Affecte une réservation existante au client identifié par son nom et son prénom.
     */
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    /**
     * Crée une réservation et le contrat associé en une seule opération.
     */
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);

    /**
     * Réservations d'un client pour un véhicule donné dont la date de fin est comprise
     * entre deux dates, triées par date de fin décroissante.
     */
    List<ReservationResponseDTO> findReservationsClientVehicule(
            String nom,
            String prenom,
            String immatriculation,
            LocalDate dateDebut,
            LocalDate dateFin);
}
