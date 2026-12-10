package tn.esprit.tpfoyer.web.dto;

import java.math.BigDecimal;

public record ChiffreAffairesAgenceResponse(
        Long idAgence,
        String nomAgence,
        BigDecimal chiffreAffaires
) {
}
