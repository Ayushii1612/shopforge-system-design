package com.shop.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class DomainArchitectureTest {

    private static final String[] DOMAIN_PREFIXES = {
            "com.shop.catalog.domain",
            "com.shop.cart.domain",
            "com.shop.pricing.domain",
            "com.shop.inventory.domain",
            "com.shop.order.domain",
            "com.shop.payment.domain",
            "com.shop.shipping.domain",
            "com.shop.user.domain",
            "com.shop.notification.domain"
    };

    private final JavaClasses shopClasses = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.shop");

    @Test
    void domainTypesDependOnlyOnJavaSharedDomainAndSameModuleDomainTypes() {
        classes()
                .that().resideInAPackage("com.shop..domain..")
                .should().onlyDependOnClassesThat(new DescribedPredicate<>("java, shared domain, or same-module domain types") {
                    @Override
                    public boolean test(JavaClass javaClass) {
                        String packageName = javaClass.getPackageName();
                        if (packageName.startsWith("java.")) {
                            return true;
                        }
                        if (packageName.startsWith("com.shop.shared.domain")) {
                            return true;
                        }
                        for (String domainPrefix : DOMAIN_PREFIXES) {
                            if (packageName.startsWith(domainPrefix)) {
                                return true;
                            }
                        }
                        return false;
                    }
                })
                .check(shopClasses);

        noClasses()
                .that().resideInAPackage("com.shop..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.springframework..", "jakarta.persistence..")
                .check(shopClasses);
    }
}