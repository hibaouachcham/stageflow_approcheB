package ma.stageflow.domain.statushistory;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "historique_statuts_candidature")
public class HistoriqueStatutCandidature {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidature_id", nullable = false)
    private Candidature candidature;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private User auteur;

    @Column(name = "date_heure", nullable = false)
    private Instant dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", nullable = false, length = 24)
    private StatutCandidature ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 24)
    private StatutCandidature nouveauStatut;

    protected HistoriqueStatutCandidature() {
    }

    public HistoriqueStatutCandidature(Candidature candidature, User auteur, Instant dateHeure,
                                       StatutCandidature ancienStatut, StatutCandidature nouveauStatut) {
        this.candidature = candidature;
        this.auteur = auteur;
        this.dateHeure = dateHeure.truncatedTo(ChronoUnit.MICROS);
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
    }

    public User getAuteur() {
        return auteur;
    }

    public Instant getDateHeure() {
        return dateHeure;
    }

    public StatutCandidature getAncienStatut() {
        return ancienStatut;
    }

    public StatutCandidature getNouveauStatut() {
        return nouveauStatut;
    }

    public Candidature getCandidature() {
        return candidature;
    }
}
