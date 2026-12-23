package ma.stageflow.domain.entreprise;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "entreprises")
public class Entreprise {
    @Id
    @Column(length = 40)
    private String identifiant;

    @Column(nullable = false, length = 160)
    private String libelle;

    protected Entreprise() {
    }

    public Entreprise(String identifiant, String libelle) {
        this.identifiant = identifiant;
        this.libelle = libelle;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getLibelle() {
        return libelle;
    }
}
