package com.universite.gestion.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Inscription d'un étudiant à une formation.
 * C'est l'entité qui relie Etudiant et Formation (relation plusieurs-à-plusieurs).
 */
@Entity
@Table(name = "inscriptions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"etudiant_id", "formation_id"}))
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    @Column(nullable = false)
    private LocalDate dateInscription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutInscription statut;

    protected Inscription() {
    }

    public Inscription(Etudiant etudiant, Formation formation) {
        this.etudiant = etudiant;
        this.formation = formation;
        this.dateInscription = LocalDate.now();
        this.statut = StatutInscription.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Formation getFormation() {
        return formation;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public StatutInscription getStatut() {
        return statut;
    }

    public void setStatut(StatutInscription statut) {
        this.statut = statut;
    }
}
