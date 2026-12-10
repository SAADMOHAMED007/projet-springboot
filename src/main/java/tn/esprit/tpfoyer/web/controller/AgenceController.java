package tn.esprit.tpfoyer.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpfoyer.service.IAgenceService;
import tn.esprit.tpfoyer.web.dto.AgenceRequest;
import tn.esprit.tpfoyer.web.dto.AgenceResponse;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences")
public class AgenceController {
    private final IAgenceService agenceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une agence")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Agence créée"), @ApiResponse(responseCode = "400", description = "Données invalides")})
    public AgenceResponse create(@Valid @RequestBody AgenceRequest request) {
        return agenceService.create(request);
    }

    @GetMapping
    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    public List<AgenceResponse> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Agence trouvée"), @ApiResponse(responseCode = "404", description = "Agence introuvable")})
    public AgenceResponse findById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        return agenceService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Agence modifiée"), @ApiResponse(responseCode = "400", description = "Données invalides"), @ApiResponse(responseCode = "404", description = "Agence introuvable")})
    public AgenceResponse update(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
                                 @Valid @RequestBody AgenceRequest request) {
        return agenceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une agence")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Agence supprimée"), @ApiResponse(responseCode = "404", description = "Agence introuvable")})
    public void deleteById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @GetMapping("/avec-contrat-superieur")
    @Operation(summary = "Agences avec un contrat dont le montant dépasse un seuil",
            description = "Requête keyword : agences possédant au moins un contrat dont le montant total "
                    + "est supérieur au montant fourni.")
    @ApiResponse(responseCode = "200", description = "Agences correspondantes")
    public List<AgenceResponse> findAgencesAvecContratSuperieurA(
            @Parameter(description = "Montant minimum (exclusif)") @RequestParam BigDecimal montant) {
        return agenceService.findAgencesAvecContratSuperieurA(montant);
    }
}
