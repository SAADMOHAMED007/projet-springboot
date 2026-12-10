package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.web.dto.AgenceRequest;
import tn.esprit.tpfoyer.web.dto.AgenceResponse;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService extends CrudService<AgenceRequest, AgenceResponse> {

    /**
     * Agences ayant au moins un contrat dont le montant total dépasse le montant fourni.
     */
    List<AgenceResponse> findAgencesAvecContratSuperieurA(BigDecimal montant);
}
