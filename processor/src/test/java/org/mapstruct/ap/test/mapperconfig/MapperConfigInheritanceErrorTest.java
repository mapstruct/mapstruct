/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import javax.tools.Diagnostic.Kind;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.junitpioneer.jupiter.DefaultLocale;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;
import org.mapstruct.ap.testutil.compilation.annotation.ProcessorOption;
import org.mapstruct.ap.testutil.runner.Compiler;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

@IssueKey("263")
class MapperConfigInheritanceErrorTest {

    private static final String CYCLE_PREFIX = "org.mapstruct.ap.test.mapperconfig.ErroneousCyclicConfigMappings.";
    private static final String REFERENCE_PREFIX = "org.mapstruct.ap.test.mapperconfig.ErroneousConfigReferences.";
    private static final String MISSING_CONFIG_MESSAGE =
        "No implementation was created for MissingParentMapper due to having a problem in the erroneous element " +
            "org.mapstruct.ap.test.mapperconfig.ErroneousMissingConfigMappings.Child. Hint: this often means that " +
            "some other annotation processor was supposed to process the erroneous element. You can also enable " +
            "MapStruct verbose mode by setting -Amapstruct.verbose=true as a compilation argument.";

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ErroneousInheritedConfigPolicy.class })
    @ProcessorOption(name = "mapstruct.unmappedTargetPolicy", value = "IGNORE")
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousInheritedConfigPolicy.class,
                kind = Kind.ERROR,
                line = 32,
                message = "Unmapped target property: \"missing\"."
            ),
            @Diagnostic(
                type = ErroneousInheritedConfigPolicy.class,
                kind = Kind.WARNING,
                line = 46,
                message = "Unmapped target property: \"missing\"."
            )
        }
    )
    void shouldUseReportingPolicyFromParentConfiguration() {
        generatedSource.forMapper( ErroneousInheritedConfigPolicy.PaymentMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousInheritedConfigPolicy.IgnoringMapper.class ).exists();
        generatedSource.forMapper( ErroneousInheritedConfigPolicy.WarningMapper.class ).exists();
        generatedSource.forMapper( ErroneousInheritedConfigPolicy.MethodOverrideMapper.class ).exists();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ErroneousCyclicConfigMappings.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousCyclicConfigMappings.class,
                kind = Kind.ERROR,
                line = 15,
                message = "Cycle in @MapperConfig for " + CYCLE_PREFIX + "SelfCycleMapper. Configuration path: " +
                    CYCLE_PREFIX + "Self -> " + CYCLE_PREFIX + "Self."
            ),
            @Diagnostic(
                type = ErroneousCyclicConfigMappings.class,
                kind = Kind.ERROR,
                line = 23,
                message = "Cycle in @MapperConfig for " + CYCLE_PREFIX + "IndirectCycleMapper. Configuration path: " +
                    CYCLE_PREFIX + "First -> " + CYCLE_PREFIX + "Second -> " + CYCLE_PREFIX + "First."
            ),
            @Diagnostic(
                type = ErroneousCyclicConfigMappings.class,
                kind = Kind.ERROR,
                line = 19,
                message = "Cycle in @MapperConfig for " + CYCLE_PREFIX + "EntryMapper. Configuration path: " +
                    CYCLE_PREFIX + "Second -> " + CYCLE_PREFIX + "First -> " + CYCLE_PREFIX + "Second."
            )
        }
    )
    void shouldReportConfigurationCyclesAndProcessIndependentMappers() {
        generatedSource.forMapper( ErroneousCyclicConfigMappings.SelfCycleMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousCyclicConfigMappings.IndirectCycleMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousCyclicConfigMappings.EntryMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousCyclicConfigMappings.IndependentMapper.class ).exists();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ErroneousConfigReferences.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousConfigReferences.class,
                kind = Kind.ERROR,
                line = 15,
                message = "Invalid configuration type java.lang.String referenced by " +
                    REFERENCE_PREFIX + "UnannotatedParent.config for " + REFERENCE_PREFIX + "UnannotatedParentMapper." +
                    " Expected a type annotated with @MapperConfig."
            ),
            @Diagnostic(
                type = ErroneousConfigReferences.class,
                kind = Kind.ERROR,
                line = 19,
                message = "Invalid configuration type java.lang.Void referenced by " +
                    REFERENCE_PREFIX + "BoxedVoidParent.config for " + REFERENCE_PREFIX + "BoxedVoidParentMapper." +
                    " Expected a type annotated with @MapperConfig."
            ),
            @Diagnostic(
                type = ErroneousConfigReferences.class,
                kind = Kind.ERROR,
                line = 23,
                message = "Invalid configuration type int referenced by " +
                    REFERENCE_PREFIX + "PrimitiveParent.config for " + REFERENCE_PREFIX + "PrimitiveParentMapper." +
                    " Expected a type annotated with @MapperConfig."
            ),
            @Diagnostic(
                type = ErroneousConfigReferences.class,
                kind = Kind.ERROR,
                line = 27,
                message = "Invalid configuration type java.lang.String[] referenced by " +
                    REFERENCE_PREFIX + "ArrayParent.config for " + REFERENCE_PREFIX + "ArrayParentMapper." +
                    " Expected a type annotated with @MapperConfig."
            ),
            @Diagnostic(
                type = ErroneousConfigReferences.class,
                kind = Kind.ERROR,
                line = 31,
                message = "Invalid configuration type " + REFERENCE_PREFIX + "IndependentMapper" + " referenced by " +
                    REFERENCE_PREFIX + "MapperParent.config for " + REFERENCE_PREFIX + "MapperParentMapper." +
                    " Expected a type annotated with @MapperConfig."
            ),
            @Diagnostic(
                type = ErroneousConfigReferences.class,
                kind = Kind.ERROR,
                line = 60,
                message = "Invalid configuration type java.lang.String referenced by " +
                    REFERENCE_PREFIX + "InvalidDirectConfigMapper.config for " +
                    REFERENCE_PREFIX + "InvalidDirectConfigMapper. Expected a type annotated with @MapperConfig."
            )
        }
    )
    void shouldReportInvalidConfigurationReferences() {
        generatedSource.forMapper( ErroneousConfigReferences.UnannotatedParentMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousConfigReferences.BoxedVoidParentMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousConfigReferences.PrimitiveParentMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousConfigReferences.ArrayParentMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousConfigReferences.MapperParentMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousConfigReferences.InvalidDirectConfigMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousConfigReferences.IndependentMapper.class ).exists();
    }

    @ProcessorTest(Compiler.JDK)
    @DefaultLocale("en")
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ErroneousMissingConfigMappings.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousMissingConfigMappings.class,
                kind = Kind.ERROR,
                line = 15,
                messageRegExp = "cannot find symbol.*MissingParentConfig"
            ),
            @Diagnostic(
                type = ErroneousMissingConfigMappings.class,
                kind = Kind.ERROR,
                line = 20,
                message = MISSING_CONFIG_MESSAGE
            )
        }
    )
    void shouldDeferMissingConfigurationInJavac() {
        generatedSource.forMapper( ErroneousMissingConfigMappings.MissingParentMapper.class ).doesNotExist();
    }

    @ProcessorTest(Compiler.ECLIPSE)
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ErroneousMissingConfigMappings.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousMissingConfigMappings.class,
                kind = Kind.ERROR,
                line = 15,
                message = "MissingParentConfig cannot be resolved to a type"
            ),
            @Diagnostic(
                type = ErroneousMissingConfigMappings.class,
                kind = Kind.ERROR,
                line = 20,
                message = MISSING_CONFIG_MESSAGE
            )
        }
    )
    void shouldDeferMissingConfigurationInEclipse() {
        generatedSource.forMapper( ErroneousMissingConfigMappings.MissingParentMapper.class ).doesNotExist();
    }

    @ProcessorTest
    @WithClasses({ ChainedPaymentMappings.class, ErroneousChainedUses.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousChainedUses.class,
                kind = Kind.ERROR,
                line = 43,
                messageRegExp = "Ambiguous mapping methods found for mapping property.*" +
                    "AlternativeCurrencyMapper.map.*CurrencyMapper.map.*"
            ),
            @Diagnostic(
                type = ErroneousChainedUses.class,
                kind = Kind.ERROR,
                line = 52,
                messageRegExp = "Can't map property .*CurrencyDto currency.* to .*Currency currency.*"
            )
        }
    )
    void shouldReportAmbiguousUsesAndHonorDisabledSubMappingGeneration() {
        generatedSource.forMapper( ErroneousChainedUses.AmbiguousMapper.class ).doesNotExist();
        generatedSource.forMapper( ErroneousChainedUses.NoSubMappingMapper.class ).doesNotExist();
    }

    @ProcessorTest
    @WithClasses(ErroneousChainedPolicies.class)
    @ProcessorOption(name = "mapstruct.unmappedSourcePolicy", value = "IGNORE")
    @ProcessorOption(name = "mapstruct.unmappedTargetPolicy", value = "ERROR")
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousChainedPolicies.class,
                kind = Kind.ERROR,
                line = 46,
                messageRegExp = "possibly lossy conversion from long to int"
            ),
            @Diagnostic(
                type = ErroneousChainedPolicies.class,
                kind = Kind.ERROR,
                line = 48,
                message = "Unmapped source property: \"extra\"."
            ),
            @Diagnostic(
                type = ErroneousChainedPolicies.class,
                kind = Kind.ERROR,
                line = 50,
                message = "Unmapped target property: \"extra\"."
            )
        }
    )
    void shouldApplyInheritedPoliciesAndFallBackToProcessorOptionForUnspecifiedTargetPolicy() {
        generatedSource.forMapper( ErroneousChainedPolicies.StrictMapper.class ).doesNotExist();
    }

}
