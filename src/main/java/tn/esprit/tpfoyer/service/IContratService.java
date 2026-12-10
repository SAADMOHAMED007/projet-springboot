package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.web.dto.ChiffreAffairesAgenceResponse;
import tn.esprit.tpfoyer.web.dto.ContratDTO;
import tn.esprit.tpfoyer.web.dto.ContratRequest;

import java.time.LocalDate;
import java.util.List;

public interface IContratService extends CrudService<ContratRequest, ContratDTO> {

    /**
     * Affecte le contrat signé à la date donnée à la réservation qui couvre la période donnée.
     */
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    /**
     * Liste des contrats d'un client identifié par son nom et son prénom.
     */
    List<ContratDTO> findContratsParClient(String nom, String prenom);

    /**
     * Chiffre d'affaires par agence (somme des montants de contrats).
     */
    List<ChiffreAffairesAgenceResponse> chiffreAffairesParAgence();

    /**
     * Contrats arrivant à échéance sous {@code heures} heures.
     */
    List<ContratDTO> findContratsArrivantAEcheanceSous(int heures);
}
