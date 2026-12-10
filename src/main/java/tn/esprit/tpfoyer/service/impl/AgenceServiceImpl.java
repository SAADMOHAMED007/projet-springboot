package tn.esprit.tpfoyer.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer.domain.Agence;
import tn.esprit.tpfoyer.repository.IAgenceRepository;
import tn.esprit.tpfoyer.service.IAgenceService;
import tn.esprit.tpfoyer.web.dto.AgenceRequest;
import tn.esprit.tpfoyer.web.dto.AgenceResponse;
import tn.esprit.tpfoyer.web.mapper.AgenceMapper;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl extends AbstractCrudService<Agence, AgenceRequest, AgenceResponse>
        implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    protected JpaRepository<Agence, Long> repository() {
        return agenceRepository;
    }

    @Override
    protected AgenceMapper mapper() {
        return agenceMapper;
    }

    @Override
    protected String entityName() {
        return "Agence";
    }

    @Override
    protected void validate(Agence agence) {
        if (agence.getNom() == null || agence.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom de l'agence est obligatoire");
        }
    }

    @Override
    protected void copyMutableFields(Agence existing, Agence updates) {
        existing.setNom(updates.getNom());
        existing.setVille(updates.getVille());
        existing.setAdresse(updates.getAdresse());
        existing.setTelephone(updates.getTelephone());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponse> findAgencesAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository
                .findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream()
                .map(agenceMapper::toResponse)
                .toList();
    }
}
