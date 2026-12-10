package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpfoyer.domain.CategorieVehicule;
import tn.esprit.tpfoyer.domain.StatutReservation;
import tn.esprit.tpfoyer.domain.StatutVehicule;
import tn.esprit.tpfoyer.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation);

    /**
     * Véhicules disponibles dans une ville pour une catégorie et une période données.
     * Un véhicule est exclu s'il possède une réservation non annulée qui chevauche la période
     * (deux périodes [d1, f1] et [d2, f2] se chevauchent si d1 &lt;= f2 et f1 &gt;= d2).
     */
    @Query("""
            select v
            from Vehicule v
            where lower(v.agence.ville) = lower(:ville)
              and v.categorie = :categorie
              and v.statut <> :statutMaintenance
              and not exists (
                  select r
                  from Reservation r
                  where r.vehicule = v
                    and r.statut <> :statutAnnulee
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut
              )
            order by v.tarifJournalier asc, v.idVehicule asc
            """)
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("statutMaintenance") StatutVehicule statutMaintenance,
            @Param("statutAnnulee") StatutReservation statutAnnulee);
}
