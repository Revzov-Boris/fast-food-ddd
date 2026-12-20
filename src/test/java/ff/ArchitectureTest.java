package ff;

import com.tngtech.archunit.junit.*;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

@AnalyzeClasses(packages = "ff")
class ArchitectureTest {
    @ArchTest
    static final ArchRule layers = noClasses().that().resideInAPackage("..purchasing.presentation..").should().dependOnClassesThat().resideInAPackage("..purchasing.infrastructure..");
    @ArchTest
    static final ArchRule ports = noClasses().that().resideInAnyPackage("..inventory.domain..", "..inventory.application..").should().dependOnClassesThat().resideInAPackage("..inventory.adapter..");
    @ArchTest
    static final ArchRule cqrs = noClasses().that().resideInAPackage("..orders.command..").should().dependOnClassesThat().resideInAPackage("..orders.query..");
}
