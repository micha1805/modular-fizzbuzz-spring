package be.plainchamp.fizzbuzz.domain;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class DomainBoundaryTest {

    @Test
    void domainDependsOnlyOnTheJdk() {
        JavaClasses domain = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("be.plainchamp.fizzbuzz.domain");

        noClasses()
                .that().resideInAPackage("be.plainchamp.fizzbuzz.domain..")
                .should().dependOnClassesThat().resideOutsideOfPackages(
                        "be.plainchamp.fizzbuzz.domain..",
                        "java..")
                .because("domain rules must stay framework-agnostic")
                .check(domain);
    }
}
