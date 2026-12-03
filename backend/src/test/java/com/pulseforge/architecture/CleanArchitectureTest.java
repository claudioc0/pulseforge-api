package com.pulseforge.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Architecture guard tests using ArchUnit.
 *
 * <p>Enforces Clean Architecture dependency rules AND guarantees that no external
 * framework annotations or classes (Spring, Jakarta, Hibernate) leak into the core.</p>
 */
@DisplayName("Clean Architecture Dependency Rules")
class CleanArchitectureTest {

    private static final String BASE_PACKAGE = "com.pulseforge";

    private static final String CORE_PACKAGE             = BASE_PACKAGE + ".core..";
    private static final String CORE_DOMAIN_PACKAGE      = BASE_PACKAGE + ".core.domain..";
    private static final String CORE_USECASES_PACKAGE    = BASE_PACKAGE + ".core.usecases..";
    private static final String INFRASTRUCTURE_PACKAGE   = BASE_PACKAGE + ".infrastructure..";
    private static final String DELIVERY_PACKAGE         = BASE_PACKAGE + ".infrastructure.delivery..";
    private static final String PERSISTENCE_PACKAGE      = BASE_PACKAGE + ".infrastructure.persistence..";
    private static final String CONFIGURATION_PACKAGE    = BASE_PACKAGE + ".infrastructure.configuration..";

    private static JavaClasses allClasses;

    @BeforeAll
    static void importClasses() {
        allClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE_PACKAGE);
    }

    @Test
    @DisplayName("Core domain must not import anything from infrastructure or use cases")
    void coreDomainMustBeCompletelyIsolated() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(CORE_DOMAIN_PACKAGE)
                .should().dependOnClassesThat().resideInAnyPackage(INFRASTRUCTURE_PACKAGE, CORE_USECASES_PACKAGE)
                .because("the domain layer is the innermost ring and must not depend on outer layers");

        rule.check(allClasses);
    }

    @Test
    @DisplayName("Core (domain and use cases) must not depend on Spring, Jakarta, or Hibernate")
    void coreMustNotDependOnExternalFrameworks() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(CORE_PACKAGE)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..",
                        "jakarta..",
                        "org.hibernate.."
                )
                .because("core domain and use cases must remain 100% pure Java without framework coupling");

        rule.check(allClasses);
    }

    @Test
    @DisplayName("Core use cases must not import anything from infrastructure")
    void coreUseCasesMustNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(CORE_USECASES_PACKAGE)
                .should().dependOnClassesThat().resideInAPackage(INFRASTRUCTURE_PACKAGE)
                .because("use cases must depend only on domain objects and port interfaces");

        rule.check(allClasses);
    }

    @Test
    @DisplayName("Delivery layer must not import persistence internals directly")
    void deliveryMustNotDependOnPersistence() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(DELIVERY_PACKAGE)
                .should().dependOnClassesThat().resideInAPackage(PERSISTENCE_PACKAGE)
                .because("controllers must communicate with persistence only through use case ports");

        rule.check(allClasses);
    }

    @Test
    @DisplayName("Delivery and Persistence adapters must depend on Ports, never concrete UseCases")
    void adaptersMustNotDependOnConcreteUseCases() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage(DELIVERY_PACKAGE, PERSISTENCE_PACKAGE)
                .should().dependOnClassesThat().haveSimpleNameEndingWith("UseCase")
                .because("adapters must interact with the core exclusively through input/output port interfaces");

        rule.check(allClasses);
    }

    @Test
    @DisplayName("Full layered architecture dependencies are respected")
    void layeredArchitectureDependenciesAreRespected() {
        ArchRule rule = layeredArchitecture()
                .consideringOnlyDependenciesInAnyPackage(BASE_PACKAGE + "..")
                .layer("Domain")        .definedBy(CORE_DOMAIN_PACKAGE)
                .layer("UseCases")      .definedBy(CORE_USECASES_PACKAGE)
                .layer("Delivery")      .definedBy(DELIVERY_PACKAGE)
                .layer("Persistence")   .definedBy(PERSISTENCE_PACKAGE)
                .layer("Configuration") .definedBy(CONFIGURATION_PACKAGE)
                .whereLayer("Domain")        .mayOnlyBeAccessedByLayers("UseCases", "Persistence", "Configuration", "Delivery")
                .whereLayer("UseCases")      .mayOnlyBeAccessedByLayers("Configuration", "Delivery", "Persistence")
                .whereLayer("Persistence")   .mayOnlyBeAccessedByLayers("Configuration")
                .whereLayer("Delivery")      .mayNotBeAccessedByAnyLayer()
                .because("Clean Architecture mandates inward dependencies (adapters implement/call use case ports)");

        rule.check(allClasses);
    }
}
