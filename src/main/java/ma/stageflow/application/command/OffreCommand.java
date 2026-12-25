package ma.stageflow.application.command;

public record OffreCommand(String titre, String description, String filiereCiblee,
                           Integer dureeSemaines, String lieu, Integer nombrePostes) {
}
