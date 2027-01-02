package ma.stageflow.domain.candidature;

import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.statushistory.HistoriqueStatutCandidature;
import ma.stageflow.domain.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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

    @Column(name = "poste_attribue", nullable = false)
    private boolean posteAttribue;

    @OneToMany(mappedBy = "candidature", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HistoriqueStatutCandidature> historiqueStatuts = new ArrayList<>();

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
        this.historiqueStatuts = new ArrayList<>();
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

    public boolean isPosteAttribue() {
        return posteAttribue;
    }

    public List<HistoriqueStatutCandidature> getHistoriqueStatuts() {
        return List.copyOf(historiqueStatuts);
    }

    public void attribuerPoste() {
        if (statut != StatutCandidature.RETENUE || posteAttribue) {
            throw new IllegalStateException("Seule une candidature retenue non attribuée peut recevoir un poste.");
        }
        posteAttribue = true;
    }

    public void retirerAutomatiquement(User auteur, Instant dateHeure) {
        if (auteur == null || dateHeure == null || !retraitAutomatiqueAutorise(statut)) {
            throw new IllegalArgumentException("Retrait automatique de candidature interdit.");
        }
        historiqueStatuts.add(new HistoriqueStatutCandidature(
                this, auteur, dateHeure, statut, StatutCandidature.RETIREE));
        statut = StatutCandidature.RETIREE;
    }

    public void transitionner(User auteur, Instant dateHeure, StatutCandidature nouveauStatut) {
        if (auteur == null || dateHeure == null || nouveauStatut == null || !transitionAutorisee(nouveauStatut)) {
            throw new IllegalArgumentException("Transition de candidature interdite.");
        }
        historiqueStatuts.add(new HistoriqueStatutCandidature(this, auteur, dateHeure, statut, nouveauStatut));
        statut = nouveauStatut;
    }

    public boolean transitionAutorisee(StatutCandidature nouveauStatut) {
        return transitionAutorisee(statut, nouveauStatut);
    }

    private static boolean retraitAutomatiqueAutorise(StatutCandidature statutActuel) {
        return statutActuel == StatutCandidature.SOUMISE
                || statutActuel == StatutCandidature.EN_ETUDE
                || statutActuel == StatutCandidature.RETENUE;
    }

    public static boolean transitionAutorisee(StatutCandidature statutActuel,
                                               StatutCandidature nouveauStatut) {
        if (statutActuel == null || nouveauStatut == null) {
            return false;
        }
        return switch (statutActuel) {
            case SOUMISE -> nouveauStatut == StatutCandidature.EN_ETUDE;
            case EN_ETUDE -> nouveauStatut == StatutCandidature.RETENUE
                    || nouveauStatut == StatutCandidature.REFUSEE;
            case RETENUE, REFUSEE, RETIREE -> false;
        };
    }
}
