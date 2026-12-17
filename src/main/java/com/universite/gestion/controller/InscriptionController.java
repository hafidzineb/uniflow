package com.universite.gestion.controller;

import com.universite.gestion.dto.InscriptionDto;
import com.universite.gestion.dto.InscriptionRequest;
import com.universite.gestion.dto.StatutRequest;
import com.universite.gestion.service.InscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inscriptions")
@Tag(name = "Inscriptions", description = "Inscriptions des étudiants aux formations")
public class InscriptionController {

    private final InscriptionService service;

    public InscriptionController(InscriptionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les inscriptions, filtrables par étudiant et/ou formation")
    public List<InscriptionDto> lister(@RequestParam(required = false) Long etudiantId,
                                       @RequestParam(required = false) Long formationId) {
        return service.rechercher(etudiantId, formationId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher une inscription")
    public InscriptionDto chercher(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @Operation(summary = "Inscrire un étudiant à une formation",
            description = "409 si l'étudiant est déjà inscrit ou si la formation est complète.")
    public ResponseEntity<InscriptionDto> inscrire(@Valid @RequestBody InscriptionRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.inscrire(requete));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Changer le statut d'une inscription (ACTIVE ou ANNULEE)")
    public InscriptionDto changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest requete) {
        return service.changerStatut(id, requete.statut());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une inscription")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
