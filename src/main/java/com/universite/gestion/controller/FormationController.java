package com.universite.gestion.controller;

import com.universite.gestion.dto.InscriptionDto;
import com.universite.gestion.model.Formation;
import com.universite.gestion.service.FormationService;
import com.universite.gestion.service.InscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/formations")
@Tag(name = "Formations", description = "Gestion des formations")
public class FormationController {

    private final FormationService service;
    private final InscriptionService inscriptionService;

    public FormationController(FormationService service, InscriptionService inscriptionService) {
        this.service = service;
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    @Operation(summary = "Lister ou rechercher les formations")
    public List<Formation> lister(
            @Parameter(description = "Partie de l'intitulé, ex. devops") @RequestParam(required = false) String intitule) {
        return service.rechercher(intitule);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher une formation")
    public Formation chercher(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @Operation(summary = "Ajouter une formation")
    public ResponseEntity<Formation> ajouter(@Valid @RequestBody Formation formation) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(formation));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une formation")
    public Formation modifier(@PathVariable Long id, @Valid @RequestBody Formation donnees) {
        return service.modifier(id, donnees);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une formation (refusé si elle a des inscriptions)")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/inscriptions")
    @Operation(summary = "Lister les inscriptions d'une formation")
    public List<InscriptionDto> inscriptions(@PathVariable Long id) {
        service.trouver(id);
        return inscriptionService.rechercher(null, id);
    }
}
