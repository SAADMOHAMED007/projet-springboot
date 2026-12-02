package tn.esprit.tpfoyer.service.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer.domain.Reservation;
import tn.esprit.tpfoyer.domain.StatutReservation;
import tn.esprit.tpfoyer.domain.StatutVehicule;
import tn.esprit.tpfoyer.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *", zone = "Europe/Paris")
    @Transactional
    public void terminerLocationsEtLibererVehicules() {
        List<Reservation> reservations = reservationRepository.findByStatutAndDateFinLessThanEqual(
                StatutReservation.CONFIRMEE, LocalDate.now());

        for (Reservation reservation : reservations) {
            reservation.setStatut(StatutReservation.TERMINEE);
            if (reservation.getVehicule() != null) {
                reservation.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
            }
        }

        log.info("{} location(s) terminée(s) et véhicule(s) libéré(s).", reservations.size());
    }
}
