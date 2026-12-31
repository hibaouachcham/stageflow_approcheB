package ma.stageflow.testing;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Architecture rules for the US-05 application flow. */
@AnalyzeClasses(packages = "ma.stageflow")
class CandidatureArchitectureTest {
    @ArchTest
    static final ArchRule domainDoesNotDependOnOuterLayers = noClasses()
            .that().resideInAPackage("ma.stageflow.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "ma.stageflow.web..", "ma.stageflow.application..",
                    "ma.stageflow.persistence..", "ma.stageflow.security..");

    @ArchTest
    static final ArchRule applicationDoesNotDependOnWeb = noClasses()
            .that().resideInAPackage("ma.stageflow.application..")
            .should().dependOnClassesThat().resideInAPackage("ma.stageflow.web..");

    @ArchTest
    static final ArchRule webDoesNotDependOnPersistence = noClasses()
            .that().resideInAPackage("ma.stageflow.web..")
            .should().dependOnClassesThat().resideInAPackage("ma.stageflow.persistence..");
}
