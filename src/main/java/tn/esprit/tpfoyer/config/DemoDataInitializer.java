package tn.esprit.tpfoyer.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer.domain.Agence;
import tn.esprit.tpfoyer.domain.CategorieVehicule;
import tn.esprit.tpfoyer.domain.Client;
import tn.esprit.tpfoyer.domain.Contrat;
import tn.esprit.tpfoyer.domain.Reservation;
import tn.esprit.tpfoyer.domain.StatutReservation;
import tn.esprit.tpfoyer.domain.StatutVehicule;
import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.repository.IAgenceRepository;
import tn.esprit.tpfoyer.repository.IClientRepository;
import tn.esprit.tpfoyer.repository.IContratRepository;
import tn.esprit.tpfoyer.repository.IReservationRepository;
import tn.esprit.tpfoyer.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Jeu de données de démonstration utilisé avec le profil "demo" (base H2 en mémoire).
 * Les dates sont calculées par rapport à la date du jour afin que les requêtes
 * de démonstration (échéances, disponibilités) renvoient toujours des résultats.
 */
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final IReservationRepository reservationRepository;
    private final IContratRepository contratRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (agenceRepository.count() > 0) {
            return;
        }

        LocalDate aujourdHui = LocalDate.now();

        Agence tunis = creerAgence("AutoLoc Tunis Centre", "Tunis", "12 avenue Habib Bourguiba", "71234567");
        Agence sousse = creerAgence("AutoLoc Sousse Marina", "Sousse", "3 boulevard du 14 Janvier", "73234567");

        Vehicule citadineTunis = creerVehicule("TU-123-AB", "Renault", "Clio", CategorieVehicule.CITADINE,
                new BigDecimal("80.00"), tunis);
        Vehicule suvTunis = creerVehicule("TU-456-CD", "Hyundai", "Tucson", CategorieVehicule.SUV,
                new BigDecimal("150.00"), tunis);
        Vehicule berlineTunis = creerVehicule("TU-789-EF", "Peugeot", "508", CategorieVehicule.BERLINE,
                new BigDecimal("120.00"), tunis);
        Vehicule suvLibreTunis = creerVehicule("TU-999-GH", "Kia", "Sportage", CategorieVehicule.SUV,
                new BigDecimal("160.00"), tunis);
        Vehicule suvSousse = creerVehicule("SO-111-SO", "Toyota", "RAV4", CategorieVehicule.SUV,
                new BigDecimal("140.00"), sousse);

        Client ahmed = creerClient("Ben Ali", "Ahmed", "ahmed.benali@example.com", "98111222", "PM-1001",
                aujourdHui.minusYears(3));
        Client sarah = creerClient("Trabelsi", "Sarah", "sarah.trabelsi@example.com", "98222333", "PM-1002",
                aujourdHui.minusYears(2));
        Client youssef = creerClient("Mansour", "Youssef", "youssef.mansour@example.com", "98333444", "PM-1003",
                aujourdHui.minusYears(1));

        Reservation r1 = creerReservation(ahmed, suvTunis, aujourdHui.plusDays(5), aujourdHui.plusDays(8),
                StatutReservation.CONFIRMEE);
        Reservation r2 = creerReservation(ahmed, citadineTunis, aujourdHui.minusDays(10), aujourdHui.minusDays(8),
                StatutReservation.TERMINEE);
        Reservation r3 = creerReservation(sarah, berlineTunis, aujourdHui, aujourdHui.plusDays(1),
                StatutReservation.CONFIRMEE);
        creerReservation(sarah, suvTunis, aujourdHui.plusDays(15), aujourdHui.plusDays(17),
                StatutReservation.EN_ATTENTE);
        Reservation r5 = creerReservation(youssef, citadineTunis, aujourdHui.plusDays(4), aujourdHui.plusDays(6),
                StatutReservation.CONFIRMEE);
        Reservation r6 = creerReservation(youssef, suvSousse, aujourdHui.minusDays(3), aujourdHui.minusDays(1),
                StatutReservation.TERMINEE);
        creerReservation(ahmed, suvTunis, aujourdHui.plusDays(20), aujourdHui.plusDays(22),
                StatutReservation.CONFIRMEE);

        creerContrat(r1, aujourdHui.plusDays(4), new BigDecimal("600.00"));
        creerContrat(r2, aujourdHui.minusDays(11), new BigDecimal("240.00"));
        creerContrat(r3, aujourdHui, new BigDecimal("300.00"));
        creerContrat(r5, aujourdHui.plusDays(3), new BigDecimal("160.00"));
        creerContrat(r6, aujourdHui.minusDays(4), new BigDecimal("420.00"));
    }

    private Agence creerAgence(String nom, String ville, String adresse, String telephone) {
        Agence agence = new Agence();
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse(adresse);
        agence.setTelephone(telephone);
        return agenceRepository.save(agence);
    }

    private Vehicule creerVehicule(String immatriculation, String marque, String modele,
                                   CategorieVehicule categorie, BigDecimal tarifJournalier, Agence agence) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(immatriculation);
        vehicule.setMarque(marque);
        vehicule.setModele(modele);
        vehicule.setCategorie(categorie);
        vehicule.setTarifJournalier(tarifJournalier);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    private Client creerClient(String nom, String prenom, String email, String telephone,
                               String numPermis, LocalDate dateInscription) {
        Client client = new Client();
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);
        client.setTelephone(telephone);
        client.setNumPermis(numPermis);
        client.setDateInscription(dateInscription);
        return clientRepository.save(client);
    }

    private Reservation creerReservation(Client client, Vehicule vehicule, LocalDate dateDebut,
                                         LocalDate dateFin, StatutReservation statut) {
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dateDebut);
        reservation.setDateFin(dateFin);
        reservation.setStatut(statut);
        return reservationRepository.save(reservation);
    }

    private void creerContrat(Reservation reservation, LocalDate dateSignature, BigDecimal montantTotal) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        Contrat saved = contratRepository.save(contrat);
        reservation.setContrat(saved);
    }
}
