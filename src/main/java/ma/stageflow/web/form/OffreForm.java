package ma.stageflow.web.form;

import ma.stageflow.application.command.OffreCommand;

public class OffreForm {
    private String titre;
    private String description;
    private String filiereCiblee;
    private String dureeSemaines;
    private String lieu;
    private String nombrePostes;

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFiliereCiblee() {
        return filiereCiblee;
    }

    public void setFiliereCiblee(String filiereCiblee) {
        this.filiereCiblee = filiereCiblee;
    }

    public String getDureeSemaines() {
        return dureeSemaines;
    }

    public void setDureeSemaines(String dureeSemaines) {
        this.dureeSemaines = dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getNombrePostes() {
        return nombrePostes;
    }

    public void setNombrePostes(String nombrePostes) {
        this.nombrePostes = nombrePostes;
    }

    public OffreCommand toCommand() {
        return new OffreCommand(titre, description, filiereCiblee,
                parse(dureeSemaines), lieu, parse(nombrePostes));
    }

    private Integer parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("La durée et le nombre de postes doivent être des nombres entiers.");
        }
    }
}
