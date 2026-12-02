package tn.esprit.tpfoyer.service.scheduler;

import org.junit.jupiter.api.Test;
import tn.esprit.tpfoyer.domain.Contrat;
import tn.esprit.tpfoyer.domain.Reservation;
import tn.esprit.tpfoyer.domain.StatutReservation;
import tn.esprit.tpfoyer.domain.StatutVehicule;
import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.repository.IContratRepository;
import tn.esprit.tpfoyer.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SchedulerServiceTest {

    @Test
    void contratSchedulerFindsValidContractsEndingWithinTwoDays() {
        IContratRepository contratRepository = mock(IContratRepository.class);
        ContratSchedulerService scheduler = new ContratSchedulerService(contratRepository);

        scheduler.identifierContratsArrivantAEcheance();

        LocalDate aujourdHui = LocalDate.now();
        verify(contratRepository).findByValideTrueAndReservation_DateFinBetween(
                aujourdHui, aujourdHui.plusDays(2));
    }

    @Test
    void vehiculeSchedulerClosesExpiredConfirmedReservationsAndFreesVehicles() {
        IReservationRepository reservationRepository = mock(IReservationRepository.class);
        VehiculeSchedulerService scheduler = new VehiculeSchedulerService(reservationRepository);
        Vehicule vehicule = new Vehicule();
        vehicule.setStatut(StatutVehicule.LOUE);
        Reservation reservation = new Reservation();
        reservation.setDateFin(LocalDate.now().minusDays(1));
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);
        when(reservationRepository.findByStatutAndDateFinLessThanEqual(
                StatutReservation.CONFIRMEE, LocalDate.now())).thenReturn(List.of(reservation));

        scheduler.terminerLocationsEtLibererVehicules();

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());
    }
}
