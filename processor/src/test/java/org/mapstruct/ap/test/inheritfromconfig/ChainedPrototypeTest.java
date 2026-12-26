/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import java.lang.reflect.Method;
import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.test.inheritfromconfig.shared.RootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("263")
@WithClasses({ PaymentSource.class, PaymentTarget.class, RootConfig.class })
class ChainedPrototypeTest {

    @ProcessorTest
    @WithClasses(ParentPrototypeMappings.class)
    void shouldInheritNamedPrototypeFromRootConfig() {
        ParentPrototypeMappings.NamedMapper mapper = Mappers.getMapper( ParentPrototypeMappings.NamedMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.getClass().getDeclaredMethods() )
            .filteredOn( method -> !method.isSynthetic() )
            .extracting( Method::getName )
            .containsExactly( "map" );
    }

    @ProcessorTest
    @WithClasses(ParentPrototypeMappings.class)
    void shouldInheritInverseAndUpdateFromRootConfig() {
        ParentPrototypeMappings.ReverseMapper reverse =
            Mappers.getMapper( ParentPrototypeMappings.ReverseMapper.class );
        ParentPrototypeMappings.UpdateMapper update = Mappers.getMapper( ParentPrototypeMappings.UpdateMapper.class );

        PaymentTarget target = new PaymentTarget();
        target.paymentId = "target-id";
        assertThat( reverse.reverse( target ).id ).isEqualTo( "target-id" );

        update.update( source(), target );
        assertThat( target.paymentId ).isEqualTo( "source-id" );
        assertThat( target.description ).isEqualTo( "local" );
        ParentPrototypeMappings.LocalOverrideMapper local =
            Mappers.getMapper( ParentPrototypeMappings.LocalOverrideMapper.class );
        assertThat( local.map( source() ).paymentId ).isEqualTo( "local-id" );
    }

    @ProcessorTest
    @WithClasses(ParentPrototypeMappings.class)
    void shouldApplyAllAutomaticInheritanceStrategies() {
        ParentPrototypeMappings.AutoForwardMapper forward =
            Mappers.getMapper( ParentPrototypeMappings.AutoForwardMapper.class );
        ParentPrototypeMappings.AutoReverseMapper reverse =
            Mappers.getMapper( ParentPrototypeMappings.AutoReverseMapper.class );
        ParentPrototypeMappings.AutoAllMapper all = Mappers.getMapper( ParentPrototypeMappings.AutoAllMapper.class );

        PaymentTarget forwardTarget = forward.map( source() );
        assertThat( forwardTarget.paymentId ).isEqualTo( "source-id" );
        assertThat( reverse.reverse( forwardTarget ).id ).isEqualTo( "source-id" );

        PaymentTarget allTarget = all.map( source() );
        assertThat( allTarget.paymentId ).isEqualTo( "source-id" );
        assertThat( allTarget.description ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses(MixedPrototypeMappings.class)
    void shouldConsiderPrototypesFromTheConfigurationChainAndJavaSuperinterfaces() {
        MixedPrototypeMappings.MixedMapper mapper = Mappers.getMapper( MixedPrototypeMappings.MixedMapper.class );

        assertThat( mapper.fromRoot( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.fromJavaParent( source() ).paymentId ).isEqualTo( "java-parent" );
        assertThat( mapper.fromJavaParent( null ) ).isNull();
        MixedPrototypeMappings.JavaOnlyMapper javaOnly =
            Mappers.getMapper( MixedPrototypeMappings.JavaOnlyMapper.class );
        assertThat( javaOnly.map( source() ).paymentId ).isEqualTo( "java-parent" );
        assertThat( javaOnly.map( null ) ).isNull();
    }

    @ProcessorTest
    @WithClasses(MixedPrototypeMappings.class)
    void shouldOnlyApplyExplicitInheritanceWhenRequested() {
        MixedPrototypeMappings.NoInheritanceMapper mapper =
            Mappers.getMapper( MixedPrototypeMappings.NoInheritanceMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses(MixedPrototypeMappings.class)
    void shouldApplyNamedInheritanceBetweenAvailablePrototypes() {
        MixedPrototypeMappings.TwoStepMapper mapper = Mappers.getMapper( MixedPrototypeMappings.TwoStepMapper.class );

        PaymentTarget target = mapper.map( source() );
        assertThat( target.paymentId ).isEqualTo( "source-id" );
        assertThat( target.description ).isEqualTo( "detail" );
    }

    @ProcessorTest
    @WithClasses(MixedPrototypeMappings.class)
    void shouldInheritFromPrototypeWithMultipleSources() {
        MixedPrototypeMappings.MultiSourceMapper mapper =
            Mappers.getMapper( MixedPrototypeMappings.MultiSourceMapper.class );
        MixedPrototypeMappings.Detail detail = new MixedPrototypeMappings.Detail();
        detail.description = "extra-description";

        PaymentTarget target = mapper.map( source(), detail );
        assertThat( target.paymentId ).isEqualTo( "source-id" );
        assertThat( target.description ).isEqualTo( "extra-description" );
    }

    @ProcessorTest
    @WithClasses(MixedPrototypeMappings.class)
    void shouldOnlyInvokeDefaultCallbackInheritedByTheMapperItself() {
        MixedPrototypeMappings.ConfigOnlyMapper configOnly =
            Mappers.getMapper( MixedPrototypeMappings.ConfigOnlyMapper.class );
        MixedPrototypeMappings.ExtendingMapper extending =
            Mappers.getMapper( MixedPrototypeMappings.ExtendingMapper.class );

        assertThat( configOnly.map( source() ).description ).isEqualTo( "source-description" );
        assertThat( extending.map( source() ).description ).isEqualTo( "hook" );
    }

    @ProcessorTest
    @WithClasses({ ParentPrototypeMappings.class, ErroneousChainedPrototypes.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 36,
                messageRegExp = "Given name \"template\" matches several candidate methods:.*template\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 42,
                messageRegExp = "Given name \"template\" matches several candidate methods:.*template\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 49,
                messageRegExp = "More than one configuration prototype method is applicable.*@InheritConfiguration.*"
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 55,
                messageRegExp = "More than one configuration prototype method is applicable.*" +
                    "@InheritInverseConfiguration.*"
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 61,
                messageRegExp = "More than one configuration prototype method is applicable.*" +
                    "childTemplate\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 66,
                messageRegExp = "Given name \"unknown\" does not match the only candidate. Did you mean: \"template\"."
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 72,
                messageRegExp = "None of the candidates childTemplate\\(\\), template\\(\\) " +
                    "matches given name: \"unknown\"."
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 78,
                messageRegExp = "Given name \"unknown\" does not match the only candidate. Did you mean: \"template\"."
            ),
            @Diagnostic(
                type = ErroneousChainedPrototypes.class,
                kind = Kind.ERROR,
                line = 95,
                messageRegExp = "Cycle detected while evaluating inherited configurations. Inheritance path:" +
                    ".*child\\(.*root\\(.*child\\("
            )
        }
    )
    void shouldReportAmbiguousPrototypesAndInvalidInheritedConfigurations() {
    }

    private PaymentSource source() {
        PaymentSource source = new PaymentSource();
        source.id = "source-id";
        source.paymentId = "payment-id";
        source.description = "source-description";
        return source;
    }

}
