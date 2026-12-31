package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreConsultationService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.persistence.repository.OffreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** H2 regression coverage for literal LIKE metacharacters in US-04 filters. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OffreRechercheWildcardIntegrationTest {
    private final OffreConsultationService studentOffers;
    private final OffreService tutorOffers;
    private final OffreExamenService managerOffers;
    private final OffreRepository offers;

    @Autowired
    OffreRechercheWildcardIntegrationTest(OffreConsultationService studentOffers,
                                          OffreService tutorOffers,
                                          OffreExamenService managerOffers,
                                          OffreRepository offers) {
        this.studentOffers = studentOffers;
        this.tutorOffers = tutorOffers;
        this.managerOffers = managerOffers;
        this.offers = offers;
    }

    @ParameterizedTest
    @MethodSource("keywordLiteralCases")
    void keywordFilterMatchesLikeCharactersLiterallyAndExcludesWildcardMatches(
            String prefix, String literalSuffix, List<String> wildcardSuffixes) {
        String marker = unique(prefix);
        String keyword = marker + literalSuffix;
        Offre literal = publishedOffer("Before " + keyword + " after", "Description", "Rabat");
        wildcardSuffixes.forEach(suffix -> publishedOffer("Before " + marker + suffix + " after",
                "Description", "Rabat"));

        List<UUID> resultIds = search(keyword, null);

        assertEquals(Set.of(literal.getId()), Set.copyOf(resultIds));
    }

    private static Stream<Arguments> keywordLiteralCases() {
        return Stream.of(
                Arguments.of("Percent", "%marker", List.of("Xmarker")),
                Arguments.of("Underscore", "_marker", List.of("Xmarker")),
                Arguments.of("Escape", "!_%marker", List.of("_%marker", "!X%marker", "!_Xmarker")));
    }

    @ParameterizedTest
    @MethodSource("descriptionLiteralCases")
    void descriptionFilterMatchesLikeCharactersLiterallyAndExcludesWildcardMatches(
            String prefix, String literalSuffix, List<String> wildcardSuffixes) {
        String marker = unique(prefix);
        String keyword = marker + literalSuffix;
        Offre literal = publishedOffer("Description positive", "Only " + keyword + " here", "Rabat");
        wildcardSuffixes.forEach(suffix -> publishedOffer("Description wildcard candidate",
                "Only " + marker + suffix + " here", "Rabat"));

        List<UUID> resultIds = search(keyword, null);

        assertEquals(Set.of(literal.getId()), Set.copyOf(resultIds));
    }

    private static Stream<Arguments> descriptionLiteralCases() {
        return Stream.of(
                Arguments.of("DescriptionPercent", "%marker", List.of("Xmarker")),
                Arguments.of("DescriptionUnderscore", "_marker", List.of("Xmarker")),
                Arguments.of("DescriptionEscape", "!_%marker", List.of("_%marker", "!X%marker", "!_Xmarker")));
    }

    @Test
    void percentUnderscoreAndEscapeCharacterAreLiteralInLocationFilterToo() {
        String marker = unique("Location");
        String locationFilter = marker + "!_%place";
        Offre literal = publishedOffer("Stage correspondant", "Description",
                "Casablanca " + locationFilter + " centre");
        publishedOffer("Stage voisin underscore", "Description",
                "Casablanca " + marker + "!X%place centre");
        publishedOffer("Stage voisin percent", "Description",
                "Casablanca " + marker + "!_Xplace centre");
        publishedOffer("Stage voisin escape", "Description",
                "Casablanca " + marker + "_%place centre");

        List<UUID> resultIds = search(null, locationFilter);

        assertEquals(Set.of(literal.getId()), Set.copyOf(resultIds));
    }

    private List<UUID> search(String keyword, String location) {
        return studentOffers.listerOffres(actor("etudiant-info", "ROLE_ETUDIANT"), keyword, location)
                .stream().map(Offre::getId).toList();
    }

    private Offre publishedOffer(String title, String description, String location) {
        Offre offer = tutorOffers.creerOffre(actor("tuteur-alpha", "ROLE_TUTEUR"),
                new OffreCommand(title, description, "INFO", 12, location, 1));
        tutorOffers.soumettreBrouillon(actor("tuteur-alpha", "ROLE_TUTEUR"), offer.getId());
        managerOffers.publier(actor("responsable-info", "ROLE_RESPONSABLE"), offer.getId());
        return offers.findById(offer.getId()).orElseThrow();
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused", List.of(() -> role));
    }

    private String unique(String prefix) {
        return "US04" + prefix + UUID.randomUUID().toString().replace("-", "");
    }
}
