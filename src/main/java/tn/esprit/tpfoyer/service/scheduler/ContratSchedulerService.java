package tn.esprit.tpfoyer.service.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.tpfoyer.domain.Contrat;
import tn.esprit.tpfoyer.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * *", zone = "Europe/Paris")
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        List<Contrat> contrats = contratRepository.findByValideTrueAndReservation_DateFinBetween(
                aujourdHui, aujourdHui.plusDays(2));

        contrats.forEach(contrat -> log.info(
                "Le contrat {} arrive à échéance dans les 48 heures (fin de réservation : {}).",
                contrat.getIdContrat(), contrat.getReservation().getDateFin()));
    }
}
