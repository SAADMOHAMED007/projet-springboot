package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpfoyer.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Requête keyword : agences possédant au moins un contrat dont le montant total
     * est supérieur au montant fourni en paramètre.
     */
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            @Param("montant") BigDecimal montant);
}
