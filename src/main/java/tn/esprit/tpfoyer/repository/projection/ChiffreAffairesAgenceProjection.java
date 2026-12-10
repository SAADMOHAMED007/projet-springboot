package tn.esprit.tpfoyer.repository.projection;

import java.math.BigDecimal;

/**
 * Projection du chiffre d'affaires (somme des montants de contrats) par agence.
 */
public interface ChiffreAffairesAgenceProjection {

    Long getIdAgence();

    String getNomAgence();

    BigDecimal getChiffreAffaires();
}
