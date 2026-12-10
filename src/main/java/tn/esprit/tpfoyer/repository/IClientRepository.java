package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpfoyer.domain.Client;
import tn.esprit.tpfoyer.repository.projection.TopClientProjection;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findFirstByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    /**
     * Top des clients par nombre de réservations.
     * Le nombre de résultats est limité par le {@link org.springframework.data.domain.Pageable} fourni.
     */
    @Query("""
            select c.idClient as idClient,
                   c.nom as nom,
                   c.prenom as prenom,
                   count(r) as nombreReservations
            from Client c
            join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc, c.idClient asc
            """)
    List<TopClientProjection> findClientsClassesParReservations(org.springframework.data.domain.Pageable pageable);
}
