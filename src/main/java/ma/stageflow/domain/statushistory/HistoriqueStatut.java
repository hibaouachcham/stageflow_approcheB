package ma.stageflow.domain.statushistory;

import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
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
@Table(name = "historique_statuts_offre")
public class HistoriqueStatut {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private User auteur;

    @Column(name = "date_heure", nullable = false)
    private Instant dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", nullable = false, length = 24)
    private StatutOffre ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 24)
    private StatutOffre nouveauStatut;

    @Column(name = "motif_refus", length = 1000)
    private String motifRefus;

    protected HistoriqueStatut() {
    }

    public HistoriqueStatut(Offre offre, User auteur, Instant dateHeure,
                            StatutOffre ancienStatut, StatutOffre nouveauStatut) {
        this(offre, auteur, dateHeure, ancienStatut, nouveauStatut, null);
    }

    public HistoriqueStatut(Offre offre, User auteur, Instant dateHeure,
                            StatutOffre ancienStatut, StatutOffre nouveauStatut, String motifRefus) {
        this.offre = offre;
        this.auteur = auteur;
        this.dateHeure = dateHeure.truncatedTo(ChronoUnit.MICROS);
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.motifRefus = motifRefus;
    }

    public User getAuteur() {
        return auteur;
    }

    public Instant getDateHeure() {
        return dateHeure;
    }

    public StatutOffre getAncienStatut() {
        return ancienStatut;
    }

    public StatutOffre getNouveauStatut() {
        return nouveauStatut;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public Offre getOffre() {
        return offre;
    }
}
