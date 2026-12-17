package com.universite.gestion.controller;

import com.universite.gestion.dto.InscriptionDto;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.service.EtudiantService;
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
@RequestMapping("/api/etudiants")
@Tag(name = "Étudiants", description = "Gestion et recherche des étudiants")
public class EtudiantController {

    private final EtudiantService service;
    private final InscriptionService inscriptionService;

    public EtudiantController(EtudiantService service, InscriptionService inscriptionService) {
        this.service = service;
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    @Operation(summary = "Lister ou rechercher les étudiants",
            description = "Sans paramètre : tous les étudiants. Filtres possibles par nom (partiel) et par code de formation.")
    public List<Etudiant> lister(
            @Parameter(description = "Partie du nom, ex. ali") @RequestParam(required = false) String nom,
            @Parameter(description = "Code de la formation, ex. JAVA") @RequestParam(required = false) String formation) {
        return service.rechercher(nom, formation);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher un étudiant")
    public Etudiant chercher(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @Operation(summary = "Ajouter un étudiant")
    public ResponseEntity<Etudiant> ajouter(@Valid @RequestBody Etudiant etudiant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(etudiant));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un étudiant")
    public Etudiant modifier(@PathVariable Long id, @Valid @RequestBody Etudiant donnees) {
        return service.modifier(id, donnees);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un étudiant (et ses inscriptions)")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/inscriptions")
    @Operation(summary = "Lister les inscriptions d'un étudiant")
    public List<InscriptionDto> inscriptions(@PathVariable Long id) {
        service.trouver(id);
        return inscriptionService.rechercher(id, null);
    }
}
