package ma.stageflow.testing;

import ma.stageflow.application.port.AccessScopeRepository;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

/** Imports the HTTP probe only in test application contexts. */
@TestConfiguration(proxyBeanMethods = false)
@Import(TestOnlyAccessProbe.class)
class AccessTestConfiguration {
    @Bean
    @Primary
    AccessScopeRepository testAccessScopeRepository(JdbcTemplate jdbcTemplate, UserRepository userRepository) {
        return new AccessScopeRepository() {
            @Override
            public boolean isApplicationOwnedByStudent(String applicationId, String login) {
                return exists(jdbcTemplate, """
                        select count(*) from test_application_scope
                        where application_id = ? and student_login = ?
                        """, applicationId, login);
            }

            @Override
            public boolean isOfferOwnedByTutorCompany(String offerId, String login) {
                User user = userRepository.findByLogin(login).orElse(null);
                return user != null && user.getEntreprise() != null
                        && exists(jdbcTemplate, """
                        select count(*) from test_offer_scope
                        where offer_id = ? and company_id = ?
                        """, offerId, user.getEntreprise().getIdentifiant());
            }

            @Override
            public boolean isApplicationForTutorCompany(String applicationId, String login) {
                User user = userRepository.findByLogin(login).orElse(null);
                return user != null && user.getEntreprise() != null
                        && exists(jdbcTemplate, """
                        select count(*) from test_application_scope application
                        join test_offer_scope offer on offer.offer_id = application.offer_id
                        where application.application_id = ? and offer.company_id = ?
                        """, applicationId, user.getEntreprise().getIdentifiant());
            }

            @Override
            public boolean isOfferTargetedToManagerProgram(String offerId, String login) {
                User user = userRepository.findByLogin(login).orElse(null);
                return user != null && user.getFiliere() != null
                        && exists(jdbcTemplate, """
                        select count(*) from test_offer_scope
                        where offer_id = ? and program_id = ?
                        """, offerId, user.getFiliere().getIdentifiant());
            }
        };
    }

    @Bean
    ApplicationRunner seedAccessScopeFixtures(JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute("create table if not exists test_offer_scope (offer_id varchar(100), company_id varchar(100), program_id varchar(100))");
            jdbcTemplate.execute("create table if not exists test_application_scope (application_id varchar(100), student_login varchar(100), offer_id varchar(100))");
            jdbcTemplate.update("delete from test_application_scope");
            jdbcTemplate.update("delete from test_offer_scope");
            jdbcTemplate.update("insert into test_offer_scope values (?, ?, ?)", "test-offre-alpha", "ALPHA", "INFO");
            jdbcTemplate.update("insert into test_offer_scope values (?, ?, ?)", "test-offre-beta", "BETA", "RESEAUX");
            jdbcTemplate.update("insert into test_offer_scope values (?, ?, ?)", "test-offre-info", "ALPHA", "INFO");
            jdbcTemplate.update("insert into test_offer_scope values (?, ?, ?)", "test-offre-reseaux", "BETA", "RESEAUX");
            jdbcTemplate.update("insert into test_application_scope values (?, ?, ?)",
                    "test-candidature-info-owned", "etudiant-info", "test-offre-alpha");
            jdbcTemplate.update("insert into test_application_scope values (?, ?, ?)",
                    "test-candidature-reseaux-owned", "etudiant-reseaux", "test-offre-beta");
            jdbcTemplate.update("insert into test_application_scope values (?, ?, ?)",
                    "test-candidature-alpha", "etudiant-info", "test-offre-alpha");
            jdbcTemplate.update("insert into test_application_scope values (?, ?, ?)",
                    "test-candidature-beta", "etudiant-reseaux", "test-offre-beta");
        };
    }

    private static boolean exists(JdbcTemplate jdbcTemplate, String sql, String resourceId, String login) {
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, resourceId, login);
        return count != null && count > 0;
    }
}
