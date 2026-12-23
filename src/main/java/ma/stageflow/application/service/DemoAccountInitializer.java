package ma.stageflow.application.service;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.EntrepriseRepository;
import ma.stageflow.persistence.repository.FiliereRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Profile({"demo", "test"})
@Component
public class DemoAccountInitializer implements ApplicationRunner, EnvironmentAware {
    private static final Logger LOGGER = LoggerFactory.getLogger(DemoAccountInitializer.class);

    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private Environment environment;

    public DemoAccountInitializer(FiliereRepository filieres, EntrepriseRepository entreprises,
                                  UserRepository users, PasswordEncoder passwordEncoder) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        installStableTestPasswords();
        List<AccountDefinition> accounts = accountDefinitions();
        validatePasswords(accounts);

        Filiere info = ensureFiliere("INFO", "Informatique");
        Filiere reseaux = ensureFiliere("RESEAUX", "Réseaux");
        Entreprise alpha = ensureEntreprise("ALPHA", "Entreprise Alpha");
        Entreprise beta = ensureEntreprise("BETA", "Entreprise Beta");

        for (AccountDefinition account : accounts) {
            Filiere accountFiliere = account.filiereId() == null ? null
                    : account.filiereId().equals(info.getIdentifiant()) ? info : reseaux;
            Entreprise accountCompany = account.entrepriseId() == null ? null
                    : account.entrepriseId().equals(alpha.getIdentifiant()) ? alpha : beta;
            createOrVerifyUser(account, accountFiliere, accountCompany);
        }

        LOGGER.info("Demo reference data and accounts initialized or verified.");
    }

    private void installStableTestPasswords() {
        if (!(environment instanceof ConfigurableEnvironment configurableEnvironment)
                || !List.of(configurableEnvironment.getActiveProfiles()).contains("test")) {
            return;
        }
        Map<String, Object> generatedPasswords = new HashMap<>();
        for (String login : List.of("etudiant-info", "etudiant-reseaux", "responsable-info",
                "responsable-reseaux", "tuteur-alpha", "tuteur-beta")) {
            generatedPasswords.put("stageflow.demo.users." + login + ".password", UUID.randomUUID().toString());
        }
        configurableEnvironment.getPropertySources().addFirst(
                new MapPropertySource("generated-stageflow-test-passwords", generatedPasswords));
    }

    private List<AccountDefinition> accountDefinitions() {
        return List.of(
                account("etudiant-info", "STAGEFLOW_DEMO_ETUDIANT_INFO_PASSWORD", UserRole.ETUDIANT, "INFO", null),
                account("etudiant-reseaux", "STAGEFLOW_DEMO_ETUDIANT_RESEAUX_PASSWORD", UserRole.ETUDIANT, "RESEAUX", null),
                account("responsable-info", "STAGEFLOW_DEMO_RESPONSABLE_INFO_PASSWORD", UserRole.RESPONSABLE, "INFO", null),
                account("responsable-reseaux", "STAGEFLOW_DEMO_RESPONSABLE_RESEAUX_PASSWORD", UserRole.RESPONSABLE, "RESEAUX", null),
                account("tuteur-alpha", "STAGEFLOW_DEMO_TUTEUR_ALPHA_PASSWORD", UserRole.TUTEUR, null, "ALPHA"),
                account("tuteur-beta", "STAGEFLOW_DEMO_TUTEUR_BETA_PASSWORD", UserRole.TUTEUR, null, "BETA")
        );
    }

    private AccountDefinition account(String login, String environmentKey, UserRole role,
                                      String filiereId, String entrepriseId) {
        String property = "stageflow.demo.users." + login + ".password";
        return new AccountDefinition(login, environmentKey, role, filiereId, entrepriseId,
                environment.getProperty(property, "").trim());
    }

    private void validatePasswords(List<AccountDefinition> accounts) {
        List<String> missing = new ArrayList<>();
        for (AccountDefinition account : accounts) {
            if (account.password().isBlank()) {
                missing.add(account.environmentKey());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing required demo password environment variables: " + missing);
        }
    }

    private Filiere ensureFiliere(String id, String label) {
        Filiere existing = filieres.findById(id).orElse(null);
        if (existing == null) {
            return filieres.save(new Filiere(id, label));
        }
        if (!existing.getLibelle().equals(label)) {
            throw new IllegalStateException("Existing filiere " + id + " has an inconsistent label.");
        }
        return existing;
    }

    private Entreprise ensureEntreprise(String id, String label) {
        Entreprise existing = entreprises.findById(id).orElse(null);
        if (existing == null) {
            return entreprises.save(new Entreprise(id, label));
        }
        if (!existing.getLibelle().equals(label)) {
            throw new IllegalStateException("Existing company " + id + " has an inconsistent label.");
        }
        return existing;
    }

    private void createOrVerifyUser(AccountDefinition account,
                                    Filiere expectedFiliere, Entreprise expectedEntreprise) {
        User existing = users.findByLogin(account.login()).orElse(null);
        String encodedPassword = passwordEncoder.encode(account.password());
        if (existing == null) {
            users.save(new User(account.login(), encodedPassword, account.role(),
                    expectedFiliere, expectedEntreprise));
            return;
        }
        verifyAssociation(existing, account.role(), expectedFiliere, expectedEntreprise);
        if (!passwordEncoder.matches(account.password(), existing.getPasswordHash())) {
            existing.setPasswordHash(encodedPassword);
            users.save(existing);
        }
    }

    private void verifyAssociation(User user, UserRole expectedRole,
                                   Filiere expectedFiliere, Entreprise expectedEntreprise) {
        boolean roleMatches = user.getRole() == expectedRole;
        boolean filiereMatches = sameId(user.getFiliere(), expectedFiliere);
        boolean companyMatches = sameId(user.getEntreprise(), expectedEntreprise);
        if (!roleMatches || !filiereMatches || !companyMatches) {
            throw new IllegalStateException("Existing demo account " + user.getLogin()
                    + " has an inconsistent role or organizational attachment.");
        }
    }

    private boolean sameId(Filiere actual, Filiere expected) {
        return Objects.equals(actual == null ? null : actual.getIdentifiant(),
                expected == null ? null : expected.getIdentifiant());
    }

    private boolean sameId(Entreprise actual, Entreprise expected) {
        return Objects.equals(actual == null ? null : actual.getIdentifiant(),
                expected == null ? null : expected.getIdentifiant());
    }

    private record AccountDefinition(String login, String environmentKey, UserRole role,
                                     String filiereId, String entrepriseId, String password) {
    }
}
