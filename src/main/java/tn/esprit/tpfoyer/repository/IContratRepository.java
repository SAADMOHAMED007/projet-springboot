package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpfoyer.domain.Contrat;
import tn.esprit.tpfoyer.repository.projection.ChiffreAffairesAgenceProjection;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    Optional<Contrat> findFirstByDateSignature(LocalDate dateSignature);

    List<Contrat> findByValideTrueAndReservation_DateFinBetween(LocalDate debut, LocalDate fin);

    /**
     * Requête keyword : contrats d'un client identifié par son nom et son prénom.
     */
    List<Contrat> findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCaseOrderByDateSignatureDesc(
            @Param("nom") String nom,
            @Param("prenom") String prenom);

    /**
     * Chiffre d'affaires (somme des montants de contrats) par agence.
     */
    @Query("""
            select c.reservation.vehicule.agence.idAgence as idAgence,
                   c.reservation.vehicule.agence.nom as nomAgence,
                   sum(c.montantTotal) as chiffreAffaires
            from Contrat c
            where c.reservation is not null
              and c.reservation.vehicule is not null
              and c.reservation.vehicule.agence is not null
            group by c.reservation.vehicule.agence.idAgence, c.reservation.vehicule.agence.nom
            order by sum(c.montantTotal) desc
            """)
    List<ChiffreAffairesAgenceProjection> chiffreAffairesParAgence();

    /**
     * Contrats dont la réservation se termine entre deux dates (bornes incluses).
     * Le service calcule la borne haute à partir du nombre d'heures demandé.
     */
    @Query("""
            select c
            from Contrat c
            where c.reservation is not null
              and c.reservation.dateFin >= :dateDebut
              and c.reservation.dateFin <= :dateLimite
            order by c.reservation.dateFin asc, c.idContrat asc
            """)
    List<Contrat> findContratsArrivantAEcheance(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateLimite") LocalDate dateLimite);
}
