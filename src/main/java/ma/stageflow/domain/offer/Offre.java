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
        statut = StatutOffre.SOUMISE;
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
