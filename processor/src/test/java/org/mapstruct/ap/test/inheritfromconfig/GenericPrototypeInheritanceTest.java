/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Locale;
import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.test.inheritfromconfig.shared.BoundedConfig;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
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
@WithClasses({
    PaymentSource.class,
    PaymentTarget.class,
    DetailedSource.class,
    DetailedTarget.class,
    BoundedConfig.class
})
class GenericPrototypeInheritanceTest {

    @ProcessorTest
    @WithClasses(TwoStepGenericMappings.class)
    void shouldResolveTheParentForTheIntermediatePrototype() {
        TwoStepGenericMappings.DetailedOnlyMapper mapper =
            Mappers.getMapper( TwoStepGenericMappings.DetailedOnlyMapper.class );

        assertInheritedMappings( mapper.mapDetailed( detailedSource() ) );
    }

    @ProcessorTest
    @WithClasses(TwoStepGenericMappings.class)
    void shouldInheritBothMappingsWhenTheBaseMethodIsDeclaredFirst() {
        TwoStepGenericMappings.BaseFirstMapper mapper =
            Mappers.getMapper( TwoStepGenericMappings.BaseFirstMapper.class );

        assertInheritedMappings( mapper.map( source() ) );
        assertInheritedMappings( mapper.mapDetailed( detailedSource() ) );
    }

    @ProcessorTest
    @WithClasses({ TwoStepGenericMappings.class, DetailedFirstMapper.class })
    void shouldInheritBothMappingsWhenTheDetailedMethodIsDeclaredFirst() {
        DetailedFirstMapper mapper = Mappers.getMapper( DetailedFirstMapper.class );

        assertInheritedMappings( mapper.mapDetailed( detailedSource() ) );
        assertInheritedMappings( mapper.map( source() ) );
    }

    @ProcessorTest
    @WithClasses(TwoStepGenericMappings.class)
    void shouldOnlyConsiderTheErasedPrototypeOnceForAnIntermediateMapperMethod() {
        TwoStepGenericMappings.IntermediateMapper mapper =
            Mappers.getMapper( TwoStepGenericMappings.IntermediateMapper.class );

        assertThat( mapper.map( detailedSource() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.base( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(TwoStepGenericMappings.class)
    void shouldInheritTheInverseMappingThroughTheIntermediatePrototypeInEitherOrder() {
        TwoStepGenericMappings.ReverseBaseFirstMapper baseFirst =
            Mappers.getMapper( TwoStepGenericMappings.ReverseBaseFirstMapper.class );
        TwoStepGenericMappings.ReverseDetailedFirstMapper detailedFirst =
            Mappers.getMapper( TwoStepGenericMappings.ReverseDetailedFirstMapper.class );
        PaymentTarget target = new PaymentTarget();
        target.paymentId = "base-id";
        DetailedTarget detailed = new DetailedTarget();
        detailed.paymentId = "detail-id";

        assertThat( baseFirst.reverse( target ).id ).isEqualTo( "base-id" );
        assertThat( baseFirst.reverseDetailed( detailed ).id ).isEqualTo( "detail-id" );
        assertThat( detailedFirst.reverseDetailed( detailed ).id ).isEqualTo( "detail-id" );
        assertThat( detailedFirst.reverse( target ).id ).isEqualTo( "base-id" );
    }

    @ProcessorTest
    @WithClasses(GenericSubclassMapper.class)
    void shouldInheritSubclassMappingFromTheSpecializedPrototype() {
        GenericSubclassMapper mapper = Mappers.getMapper( GenericSubclassMapper.class );

        assertThat( mapper.map( source() ) ).isExactlyInstanceOf( PaymentTarget.class );
        assertThat( mapper.map( detailedSource() ) ).isExactlyInstanceOf( DetailedTarget.class );
    }

    @ProcessorTest
    @WithClasses({ RootConfig.class, GenericIntermediateMapper.class })
    void shouldExcludeTheIntermediatePrototypeFromItsOwnCandidates() {
        GenericIntermediateMapper mapper = Mappers.getMapper( GenericIntermediateMapper.class );

        assertInheritedMappings( mapper.map( detailedSource() ) );
    }

    @ProcessorTest
    @WithClasses(GenericContextMapper.class)
    void shouldDistinguishContextTypesAfterSpecialization() {
        GenericContextMapper mapper = Mappers.getMapper( GenericContextMapper.class );

        PaymentTarget target = mapper.map( detailedSource(), Locale.ENGLISH, ZoneOffset.UTC );
        assertInheritedMappings( target );
    }

    @ProcessorTest
    @WithClasses(GenericContextConditionMapper.class)
    void shouldNotInspectContextMethodsOfAnInvalidErasedPrototype() {
        GenericContextConditionMapper mapper = Mappers.getMapper( GenericContextConditionMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericContextConditionMapper.class)
    void shouldNotInspectErasedContextMethodsWhenTheOverrideApplies() {
        GenericContextConditionMapper.SingleContextMapper mapper =
            Mappers.getMapper( GenericContextConditionMapper.SingleContextMapper.class );

        assertThat( mapper.map( detailedSource() ).paymentId ).isEqualTo( "specialized" );
        assertThat( mapper.named( detailedSource() ).paymentId ).isEqualTo( "specialized" );
    }

    @ProcessorTest
    @WithClasses({ GenericContextConditionMapper.class, ErroneousContextConditionMapper.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = GenericContextConditionMapper.class,
            kind = Kind.ERROR,
            line = 25,
            message = "@SourcePropertyName can only by applied to a String parameter."
        )
    )
    void shouldValidateContextMethodsWhenTheErasedPrototypeIsSelected() {
    }

    @ProcessorTest
    @WithClasses(GenericContextMapper.class)
    void shouldIgnoreErasedContextTypesWhenTheOverrideApplies() {
        GenericContextMapper.OverridingMapper mapper = Mappers.getMapper( GenericContextMapper.OverridingMapper.class );

        PaymentTarget target = mapper.map( detailedSource(), Locale.ENGLISH, ZoneOffset.UTC );
        assertThat( target.paymentId ).isEqualTo( "specialized" );
    }

    @ProcessorTest
    @WithClasses({ GenericContextMapper.class, ErroneousContextMapper.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = ErroneousContextMapper.class,
            kind = Kind.ERROR,
            line = 19,
            messageRegExp = "The types of @Context parameters must be unique.*"
        )
    )
    void shouldReportDuplicateContextTypesOnceWhenTwoMethodsSelectTheErasedPrototype() {
    }

    @ProcessorTest
    @WithClasses(GenericLocaleMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.SUCCEEDED,
        diagnostics = @Diagnostic(
            type = GenericLocaleMapper.class,
            kind = Kind.WARNING,
            line = 27,
            message = "The locale \" de-DE \" has whitespaces, using trimmed locale \"de-DE\" instead."
        )
    )
    void shouldTrimLocaleOnceForTheSpecializedAndErasedPrototype() {
        GenericLocaleMapper mapper = Mappers.getMapper( GenericLocaleMapper.class );
        GenericLocaleMapper.Payment payment = new GenericLocaleMapper.Payment();
        payment.amount = 15.25;

        assertThat( mapper.detailed( payment ).description ).isEqualTo( "15,25" );
        assertThat( mapper.map( payment ).description ).isEqualTo( "15,25" );
    }

    @ProcessorTest
    @WithClasses(ErroneousGenericLocaleMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousGenericLocaleMapper.class,
                kind = Kind.ERROR,
                line = 24,
                message = "Given locale \"de_DE\" is not a well-formed IETF BCP 47 language tag. " +
                    "Did you mean \"de-DE\"?"
            ),
            @Diagnostic(
                type = ErroneousGenericLocaleMapper.class,
                kind = Kind.ERROR,
                line = 27,
                message = "Given locale \"de_DE\" is not a well-formed IETF BCP 47 language tag. " +
                    "Did you mean \"de-DE\"?"
            )
        }
    )
    void shouldReportAnInvalidLocaleOncePerGenericPrototype() {
    }

    @ProcessorTest
    @WithClasses(GenericIterableMapper.class)
    void shouldInheritIterableMappingWhenOnlyTheSecondBoundIsIterable() {
        GenericIterableMapper mapper = Mappers.getMapper( GenericIterableMapper.class );

        assertThat( mapper.map( null ) ).isEmpty();
        ArrayList<String> values = new ArrayList<>();
        values.add( "payment" );
        assertThat( mapper.map( values ) ).containsExactly( "payment" );
    }

    private PaymentSource source() {
        PaymentSource source = new PaymentSource();
        source.id = "source-id";
        source.paymentId = "payment-id";
        return source;
    }

    private DetailedSource detailedSource() {
        DetailedSource source = new DetailedSource();
        source.id = "source-id";
        source.paymentId = "payment-id";
        return source;
    }

    private void assertInheritedMappings(PaymentTarget target) {
        assertThat( target.paymentId ).isEqualTo( "source-id" );
        assertThat( target.description ).isEqualTo( "detail" );
    }
}
