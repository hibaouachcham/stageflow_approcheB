package ma.stageflow.application.port;

public interface AccessScopeRepository {
    boolean isApplicationOwnedByStudent(String applicationId, String login);

    boolean isOfferOwnedByTutorCompany(String offerId, String login);

    boolean isApplicationForTutorCompany(String applicationId, String login);

    boolean isOfferTargetedToManagerProgram(String offerId, String login);
}
