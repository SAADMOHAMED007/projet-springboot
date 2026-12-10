package tn.esprit.tpfoyer.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer.domain.CategorieVehicule;
import tn.esprit.tpfoyer.domain.Equipement;
import tn.esprit.tpfoyer.domain.StatutReservation;
import tn.esprit.tpfoyer.domain.StatutVehicule;
import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.exception.ResourceNotFoundException;
import tn.esprit.tpfoyer.repository.IEquipementRepository;
import tn.esprit.tpfoyer.repository.IVehiculeRepository;
import tn.esprit.tpfoyer.service.IVehiculeService;
import tn.esprit.tpfoyer.web.dto.VehiculeDTO;
import tn.esprit.tpfoyer.web.dto.VehiculeRequest;
import tn.esprit.tpfoyer.web.mapper.VehiculeMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl extends AbstractCrudService<Vehicule, VehiculeRequest, VehiculeDTO>
        implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    protected JpaRepository<Vehicule, Long> repository() {
        return vehiculeRepository;
    }

    @Override
    protected VehiculeMapper mapper() {
        return vehiculeMapper;
    }

    @Override
    protected String entityName() {
        return "Véhicule";
    }

    @Override
    protected void validate(Vehicule vehicule) {
        if (vehicule.getTarifJournalier() == null) {
            throw new IllegalArgumentException("Le tarif journalier est obligatoire");
        }
        if (vehicule.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
    }

    @Override
    protected void copyMutableFields(Vehicule existing, Vehicule updates) {
        existing.setImmatriculation(updates.getImmatriculation());
        existing.setMarque(updates.getMarque());
        existing.setModele(updates.getModele());
        existing.setCategorie(updates.getCategorie());
        existing.setTarifJournalier(updates.getTarifJournalier());
        existing.setStatut(updates.getStatut());
        existing.setAgence(updates.getAgence());
        existing.setEquipements(updates.getEquipements());
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findEntity(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement", idEquipement));
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin) {
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être égale ou postérieure à la date de début");
        }
        return vehiculeRepository.findVehiculesDisponibles(
                        ville,
                        categorie,
                        dateDebut,
                        dateFin,
                        StatutVehicule.MAINTENANCE,
                        StatutReservation.ANNULEE)
                .stream()
                .map(vehiculeMapper::toResponse)
                .toList();
    }
}
