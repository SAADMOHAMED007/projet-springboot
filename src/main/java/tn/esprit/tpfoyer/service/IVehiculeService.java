package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.domain.CategorieVehicule;
import tn.esprit.tpfoyer.web.dto.VehiculeDTO;
import tn.esprit.tpfoyer.web.dto.VehiculeRequest;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService extends CrudService<VehiculeRequest, VehiculeDTO> {

    /**
     * Affecte un équipement existant à un véhicule existant.
     */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    /**
     * Véhicules disponibles pour une ville, une catégorie et une période données,
     * en excluant ceux ayant une réservation chevauchante.
     */
    List<VehiculeDTO> findVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin);
}
