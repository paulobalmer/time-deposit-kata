package org.ikigaidigital;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Hexagonal rules: dependencies point inwards (adapters -> application -> domain).
 */
@AnalyzeClasses(packages = "org.ikigaidigital", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String DOMAIN_INTEREST = "org.ikigaidigital.interest..";
    private static final String APPLICATION = "org.ikigaidigital.application..";
    private static final String ADAPTERS = "org.ikigaidigital.adapter..";
    private static final String CONFIG = "org.ikigaidigital.config..";

    @ArchTest
    static final ArchRule domainDependsOnNothingOutsideTheDomain =
            noClasses().that().resideInAnyPackage("org.ikigaidigital", DOMAIN_INTEREST)
                    .and().doNotHaveSimpleName("TimeDepositApplication")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(APPLICATION, ADAPTERS, CONFIG, "org.springframework..", "jakarta..");

    @ArchTest
    static final ArchRule applicationDoesNotKnowAdapters =
            noClasses().that().resideInAPackage(APPLICATION)
                    .should().dependOnClassesThat().resideInAnyPackage(ADAPTERS, CONFIG);

    @ArchTest
    static final ArchRule inboundAdaptersDoNotUseOutboundAdapters =
            noClasses().that().resideInAPackage("org.ikigaidigital.adapter.in..")
                    .should().dependOnClassesThat().resideInAPackage("org.ikigaidigital.adapter.out..");

    @ArchTest
    static final ArchRule outboundAdaptersDoNotUseInboundAdapters =
            noClasses().that().resideInAPackage("org.ikigaidigital.adapter.out..")
                    .should().dependOnClassesThat().resideInAPackage("org.ikigaidigital.adapter.in..");
}
