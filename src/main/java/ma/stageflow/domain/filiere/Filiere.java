package ma.stageflow.domain.filiere;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "filieres")
public class Filiere {
    @Id
    @Column(length = 40)
    private String identifiant;

    @Column(nullable = false, length = 120)
    private String libelle;

    protected Filiere() {
    }

    public Filiere(String identifiant, String libelle) {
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
