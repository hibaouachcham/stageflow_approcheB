package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreConsultationService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.persistence.repository.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** H2 integration coverage for US-04 CA01 to CA04. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OffreConsultationIntegrationTest {
    private final OffreConsultationService studentOffers;
    private final OffreService tutorOffers;
    private final OffreExamenService managerOffers;
    private final OffreRepository offers;

    @Autowired
    OffreConsultationIntegrationTest(OffreConsultationService studentOffers,
                                     OffreService tutorOffers,
                                     OffreExamenService managerOffers,
                                     OffreRepository offers) {
        this.studentOffers = studentOffers;
        this.tutorOffers = tutorOffers;
        this.managerOffers = managerOffers;
        this.offers = offers;
    }

    @Test
    void ca01AndCa04OnlyPublishedOffersForAuthenticatedStudentsProgramAreReturned() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        Offre infoPublished = createOffer(tutor, "INFO", "US04 INFO publiée", "Description", "Rabat");
        publish(infoPublished, "responsable-info");
        Offre networksPublished = createOffer(tutor, "RESEAUX", "US04 RESEAUX publiée", "Description", "Rabat");
        publish(networksPublished, "responsable-reseaux");
        Offre infoDraft = createOffer(tutor, "INFO", "US04 INFO brouillon", "Description", "Rabat");

        List<UUID> resultIds = studentOffers.listerOffres(actor("etudiant-info", "ROLE_ETUDIANT"), null, null)
                .stream().map(Offre::getId).toList();

        assertTrue(resultIds.contains(infoPublished.getId()));
        assertFalse(resultIds.contains(networksPublished.getId()));
        assertFalse(resultIds.contains(infoDraft.getId()));
        assertTrue(resultIds.stream().allMatch(id -> {
            Offre offer = offers.findById(id).orElseThrow();
            return "INFO".equals(offer.getFiliereCiblee().getIdentifiant())
                    && offer.getStatut() == StatutOffre.PUBLIEE;
        }));
    }

    @Test
    void ca02KeywordMatchesTitleOrDescriptionAndExcludesNeitherMatch() {
        String keyword = "Us04OrKeyword" + UUID.randomUUID().toString().replace("-", "");
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        Offre titleOnly = createAndPublish(tutor, "responsable-info", "INFO",
                "Titre " + keyword, "Description sans terme", "Rabat");
        Offre descriptionOnly = createAndPublish(tutor, "responsable-info", "INFO",
                "Titre indépendant", "La description contient " + keyword, "Casa");
        Offre noMatch = createAndPublish(tutor, "responsable-info", "INFO",
                "Titre sans terme", "Description sans terme", "Fes");

        List<UUID> resultIds = studentOffers.listerOffres(actor("etudiant-info", "ROLE_ETUDIANT"),
                        keyword.toLowerCase(), null)
                .stream().map(Offre::getId).toList();

        assertTrue(resultIds.contains(titleOnly.getId()), "title-only match must be returned");
        assertTrue(resultIds.contains(descriptionOnly.getId()), "description-only match must be returned");
        assertFalse(resultIds.contains(noMatch.getId()), "offer matching neither field must be excluded");
    }

    @Test
    void ca03LocationFilterIsCaseInsensitiveSubstringAndCombinesWithKeyword() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        String keyword = "US04Lieu" + UUID.randomUUID().toString().replace("-", "");
        Offre matching = createAndPublish(tutor, "responsable-info", "INFO",
                "Stage " + keyword, "Description", "Casablanca centre");
        Offre otherLocation = createAndPublish(tutor, "responsable-info", "INFO",
                "Stage " + keyword, "Description", "Rabat centre");
        Offre otherKeyword = createAndPublish(tutor, "responsable-info", "INFO",
                "Stage sans terme", "Description", "Casablanca nord");

        List<UUID> resultIds = studentOffers.listerOffres(actor("etudiant-info", "ROLE_ETUDIANT"),
                        keyword.toLowerCase(), "CASA")
                .stream().map(Offre::getId).toList();

        assertTrue(resultIds.contains(matching.getId()));
        assertFalse(resultIds.contains(otherLocation.getId()));
        assertFalse(resultIds.contains(otherKeyword.getId()));

        List<UUID> blankLocationIds = studentOffers.listerOffres(
                        actor("etudiant-info", "ROLE_ETUDIANT"), keyword, " \t ")
                .stream().map(Offre::getId).toList();
        assertTrue(blankLocationIds.contains(matching.getId()));
        assertTrue(blankLocationIds.contains(otherLocation.getId()));
    }

    @Test
    void ca03LocationOnlyFilterMatchesSubstringAndExcludesOtherLocations() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        String marker = "US04LieuSeul" + UUID.randomUUID().toString().replace("-", "");
        Offre matching = createAndPublish(tutor, "responsable-info", "INFO",
                marker + " lieu correspondant", "Description", "Casablanca centre");
        Offre otherLocation = createAndPublish(tutor, "responsable-info", "INFO",
                marker + " autre lieu", "Description", "Rabat centre");
        Offre otherProgram = createAndPublish(tutor, "responsable-reseaux", "RESEAUX",
                marker + " autre filière", "Description", "Casablanca centre");
        Offre unpublished = createOffer(tutor, "INFO", marker + " non publiée",
                "Description", "Casablanca centre");

        List<UUID> resultIds = studentOffers.listerOffres(
                        actor("etudiant-info", "ROLE_ETUDIANT"), null, "CASA")
                .stream().map(Offre::getId).toList();

        assertTrue(resultIds.contains(matching.getId()));
        assertFalse(resultIds.contains(otherLocation.getId()));
        assertFalse(resultIds.contains(otherProgram.getId()));
        assertFalse(resultIds.contains(unpublished.getId()));
    }

    private Offre createAndPublish(Authentication tutor, String managerLogin, String programId,
                                   String title, String description, String location) {
        Offre offer = createOffer(tutor, programId, title, description, location);
        publish(offer, managerLogin);
        return offers.findById(offer.getId()).orElseThrow();
    }

    private Offre createOffer(Authentication tutor, String programId,
                              String title, String description, String location) {
        return tutorOffers.creerOffre(tutor,
                new OffreCommand(title, description, programId, 12, location, 1));
    }

    private void publish(Offre offer, String managerLogin) {
        tutorOffers.soumettreBrouillon(actor("tuteur-alpha", "ROLE_TUTEUR"), offer.getId());
        managerOffers.publier(actor(managerLogin, "ROLE_RESPONSABLE"), offer.getId());
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused", List.of(() -> role));
    }
}
