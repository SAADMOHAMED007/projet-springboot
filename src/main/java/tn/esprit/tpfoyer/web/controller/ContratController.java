package tn.esprit.tpfoyer.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpfoyer.service.IContratService;
import tn.esprit.tpfoyer.web.dto.ChiffreAffairesAgenceResponse;
import tn.esprit.tpfoyer.web.dto.ContratDTO;
import tn.esprit.tpfoyer.web.dto.ContratRequest;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ContratDTO create(@Valid @RequestBody ContratRequest request) {
        return contratService.create(request);
    }

    @GetMapping
    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats")
    public List<ContratDTO> findAll() {
        return contratService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat trouvé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    public ContratDTO findById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        return contratService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    public ContratDTO update(@Parameter(description = "Identifiant du contrat") @PathVariable Long id,
                                  @Valid @RequestBody ContratRequest request) {
        return contratService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un contrat et ses paiements")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contrat supprimé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    public void deleteById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        contratService.deleteById(id);
    }

    @PutMapping("/reservation")
    @Operation(summary = "Affecter un contrat à une réservation",
            description = "Rattache le contrat signé à la date donnée à la réservation couvrant la période donnée.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat affecté à la réservation"),
            @ApiResponse(responseCode = "400", description = "Réservation déjà associée à un autre contrat"),
            @ApiResponse(responseCode = "404", description = "Contrat ou réservation introuvable")
    })
    public ContratDTO affecterContratAReservation(
            @Parameter(description = "Date de signature du contrat") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @Parameter(description = "Date de début de la réservation") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la réservation") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @GetMapping("/par-client")
    @Operation(summary = "Lister les contrats d'un client",
            description = "Requête keyword : contrats d'un client identifié par son nom et son prénom.")
    @ApiResponse(responseCode = "200", description = "Contrats du client")
    public List<ContratDTO> findContratsParClient(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return contratService.findContratsParClient(nom, prenom);
    }

    @GetMapping("/chiffre-affaires-par-agence")
    @Operation(summary = "Chiffre d'affaires par agence",
            description = "Somme des montants de contrats groupée par agence.")
    @ApiResponse(responseCode = "200", description = "Chiffre d'affaires par agence")
    public List<ChiffreAffairesAgenceResponse> chiffreAffairesParAgence() {
        return contratService.chiffreAffairesParAgence();
    }

    @GetMapping("/echeance")
    @Operation(summary = "Contrats arrivant à échéance",
            description = "Contrats dont la réservation se termine dans les N heures à venir (48 h par défaut).")
    @ApiResponse(responseCode = "200", description = "Contrats arrivant à échéance")
    public List<ContratDTO> findContratsArrivantAEcheance(
            @Parameter(description = "Nombre d'heures à venir") @RequestParam(defaultValue = "48") int heures) {
        return contratService.findContratsArrivantAEcheanceSous(heures);
    }
}
