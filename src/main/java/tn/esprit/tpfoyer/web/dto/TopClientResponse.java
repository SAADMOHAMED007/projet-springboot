package tn.esprit.tpfoyer.web.dto;

public record TopClientResponse(
        Long idClient,
        String nom,
        String prenom,
        Long nombreReservations
) {
}
