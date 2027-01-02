package ma.stageflow.domain.offer;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.statushistory.HistoriqueStatut;
import ma.stageflow.domain.user.User;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "offres")
public class Offre {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String description;

    @Column(name = "duree_semaines", nullable = false)
    private Integer dureeSemaines;

    @Column(nullable = false, length = 160)
    private String lieu;

    @Column(name = "nombre_postes", nullable = false)
    private Integer nombrePostes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatutOffre statut;

    @Column(name = "motif_refus", length = 1000)
    private String motifRefus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tuteur_proprietaire_id", nullable = false)
    private User tuteurProprietaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "filiere_ciblee_id", nullable = false)
    private Filiere filiereCiblee;

    @OneToMany(mappedBy = "offre", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HistoriqueStatut> historiqueStatuts = new ArrayList<>();

    protected Offre() {
    }

    public Offre(User tuteurProprietaire, Entreprise entreprise, Filiere filiereCiblee) {
        this(tuteurProprietaire, entreprise, filiereCiblee,
                new OffreDetails("Offre d'accès", "Offre créée pour les contrôles de rattachement.",
                        1, "Non précisé", 1));
    }

    public Offre(User tuteurProprietaire, Entreprise entreprise, Filiere filiereCiblee,
                 OffreDetails details) {
        this.tuteurProprietaire = tuteurProprietaire;
        this.entreprise = entreprise;
        this.filiereCiblee = filiereCiblee;
        this.titre = details.titre();
        this.description = details.description();
        this.dureeSemaines = details.dureeSemaines();
        this.lieu = details.lieu();
        this.nombrePostes = details.nombrePostes();
        this.statut = StatutOffre.BROUILLON;
        this.historiqueStatuts = new ArrayList<>();
    }

    public void modifier(String titre, String description, Filiere filiereCiblee,
                         Integer dureeSemaines, String lieu, Integer nombrePostes) {
        if (statut != StatutOffre.BROUILLON) {
            throw new IllegalStateException("Seule une offre en brouillon peut être modifiée.");
        }
        this.titre = titre;
        this.description = description;
        this.filiereCiblee = filiereCiblee;
        this.dureeSemaines = dureeSemaines;
        this.lieu = lieu;
        this.nombrePostes = nombrePostes;
    }

    public void soumettre(User auteur, Instant dateHeure) {
        if (statut != StatutOffre.BROUILLON) {
            throw new IllegalStateException("Seule une offre en brouillon peut être soumise.");
        }
        HistoriqueStatut history = new HistoriqueStatut(
                this, auteur, dateHeure, statut, StatutOffre.SOUMISE);
        historiqueStatuts.add(history);
        motifRefus = null;
        statut = StatutOffre.SOUMISE;
    }

    public void publier(User auteur, Instant dateHeure) {
        if (statut != StatutOffre.SOUMISE) {
            throw new IllegalStateException("Seule une offre soumise peut être publiée.");
        }
        HistoriqueStatut history = new HistoriqueStatut(
                this, auteur, dateHeure, statut, StatutOffre.PUBLIEE);
        historiqueStatuts.add(history);
        statut = StatutOffre.PUBLIEE;
    }

    public void pourvoir(User auteur, Instant dateHeure) {
        if (statut != StatutOffre.PUBLIEE) {
            throw new IllegalStateException("Seule une offre publiée peut être pourvue.");
        }
        historiqueStatuts.add(new HistoriqueStatut(
                this, auteur, dateHeure, statut, StatutOffre.POURVUE));
        statut = StatutOffre.POURVUE;
    }

    public void refuser(User auteur, Instant dateHeure, String motifRefus) {
        if (statut != StatutOffre.SOUMISE) {
            throw new IllegalStateException("Seule une offre soumise peut être refusée.");
        }
        if (motifRefus == null || motifRefus.isBlank()) {
            throw new IllegalArgumentException("Le motif de refus est obligatoire.");
        }
        if (motifRefus.length() > 1000) {
            throw new IllegalArgumentException("Le motif de refus ne peut pas dépasser 1000 caractères.");
        }
        HistoriqueStatut history = new HistoriqueStatut(
                this, auteur, dateHeure, statut, StatutOffre.BROUILLON, motifRefus);
        historiqueStatuts.add(history);
        this.motifRefus = motifRefus;
        statut = StatutOffre.BROUILLON;
    }

    public UUID getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public Integer getDureeSemaines() {
        return dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public Integer getNombrePostes() {
        return nombrePostes;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public User getTuteurProprietaire() {
        return tuteurProprietaire;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public Filiere getFiliereCiblee() {
        return filiereCiblee;
    }

    public List<HistoriqueStatut> getHistoriqueStatuts() {
        return List.copyOf(historiqueStatuts);
    }
}
