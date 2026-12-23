package ma.stageflow.domain.offer;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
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

/** Access-scope projection; offer workflows belong to later user stories. */
@Entity
@Table(name = "offres")
public class Offre {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tuteur_proprietaire_id", nullable = false)
    private User tuteurProprietaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "filiere_ciblee_id", nullable = false)
    private Filiere filiereCiblee;

    protected Offre() {
    }

    public Offre(User tuteurProprietaire, Entreprise entreprise, Filiere filiereCiblee) {
        this.tuteurProprietaire = tuteurProprietaire;
        this.entreprise = entreprise;
        this.filiereCiblee = filiereCiblee;
    }

    public UUID getId() {
        return id;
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
}
