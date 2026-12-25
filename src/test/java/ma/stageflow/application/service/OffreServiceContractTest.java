package ma.stageflow.application.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Public contracts expected from the US-02 offer workflow and its status history. */
class OffreServiceContractTest {
    private static final String SERVICE = "ma.stageflow.application.service.OffreService";
    private static final String COMMAND = "ma.stageflow.application.command.OffreCommand";
    private static final String OFFER = "ma.stageflow.domain.offer.Offre";
    private static final String HISTORY = "ma.stageflow.domain.statushistory.HistoriqueStatut";
    private static final String STATUS = "ma.stageflow.domain.offer.StatutOffre";

    @Test
    void serviceExposesCreateEditDraftAndSubmitContracts() throws Exception {
        Class<?> service = Class.forName(SERVICE);

        assertAll(
                () -> assertMethod(service, "creerOffre", "org.springframework.security.core.Authentication", COMMAND),
                () -> assertMethod(service, "modifierBrouillon", "org.springframework.security.core.Authentication",
                        UUID.class.getName(), COMMAND),
                () -> assertMethod(service, "soumettreBrouillon", "org.springframework.security.core.Authentication",
                        UUID.class.getName()));
    }

    @Test
    void offerHistoryExposesActorTimestampAndPreviousAndNextStatuses() throws Exception {
        Class<?> history = Class.forName(HISTORY);
        Class<?> user = Class.forName("ma.stageflow.domain.user.User");
        Class<?> status = Class.forName(STATUS);

        assertAll(
                () -> assertGetter(history, "getAuteur", user),
                () -> assertGetter(history, "getDateHeure", Instant.class),
                () -> assertGetter(history, "getAncienStatut", status),
                () -> assertGetter(history, "getNouveauStatut", status));
    }

    private void assertMethod(Class<?> owner, String name, String... parameterTypeNames) throws Exception {
        Class<?>[] parameters = new Class<?>[parameterTypeNames.length];
        for (int index = 0; index < parameterTypeNames.length; index++) {
            parameters[index] = Class.forName(parameterTypeNames[index]);
        }
        Method method = owner.getMethod(name, parameters);
        assertNotNull(method);
        assertEquals(OFFER, method.getReturnType().getName(), name + " must return Offre");
    }

    private void assertGetter(Class<?> owner, String name, Class<?> expectedType) throws Exception {
        assertEquals(expectedType, owner.getMethod(name).getReturnType(), name + " return type");
    }
}
