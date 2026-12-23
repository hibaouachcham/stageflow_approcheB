package ma.stageflow.domain.candidature;

import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/** Access-scope projection; application workflows belong to later user stories. */
@Entity
@Table(name = "candidatures")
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

    protected Candidature() {
    }

    public Candidature(User etudiant, Offre offre) {
        this.etudiant = etudiant;
        this.offre = offre;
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
}
