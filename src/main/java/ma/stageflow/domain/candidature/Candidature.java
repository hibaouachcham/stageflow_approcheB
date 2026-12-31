package ma.stageflow.domain.candidature;

import ma.stageflow.domain.offer.Offre;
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
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

/** Candidature déposée par un étudiant sur une offre. */
@Entity
@Table(name = "candidatures", uniqueConstraints = {
        @UniqueConstraint(name = "uk_candidature_etudiant_offre", columnNames = {"etudiant_id", "offre_id"})
})
public class Candidature {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private User etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @Column(name = "lettre_motivation", nullable = false, columnDefinition = "text")
    private String lettreMotivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatutCandidature statut;

    protected Candidature() {
    }

    /** Compatibility constructor for access-scope test fixtures that do not exercise application content. */
    public Candidature(User etudiant, Offre offre) {
        this(etudiant, offre, "");
    }

    public Candidature(User etudiant, Offre offre, String lettreMotivation) {
        this.etudiant = etudiant;
        this.offre = offre;
        this.lettreMotivation = lettreMotivation;
        this.statut = StatutCandidature.SOUMISE;
    }

    public UUID getId() {
        return id;
    }

    public User getEtudiant() {
        return etudiant;
    }

    public Offre getOffre() {
        return offre;
    }

    public String getLettreMotivation() {
        return lettreMotivation;
    }

    public StatutCandidature getStatut() {
        return statut;
    }
}
