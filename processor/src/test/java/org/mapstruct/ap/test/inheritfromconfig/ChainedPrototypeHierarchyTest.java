/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.test.inheritfromconfig.GenericPrototypeMappings.Merchant;
import org.mapstruct.ap.test.inheritfromconfig.shared.BoundedConfig;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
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
class ChainedPrototypeHierarchyTest {

    @ProcessorTest
    @WithClasses(RepeatedPrototypeMappings.class)
    void shouldOnlyConsiderAPrototypeOnceThroughConfigAndExtends() {
        RepeatedPrototypeMappings.BothRoutesMapper mapper =
            Mappers.getMapper( RepeatedPrototypeMappings.BothRoutesMapper.class );
        RepeatedPrototypeMappings.DiamondMapper diamond =
            Mappers.getMapper( RepeatedPrototypeMappings.DiamondMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.named( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( diamond.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(RepeatedPrototypeMappings.class)
    void shouldPreserveJavaOverridesWithoutTreatingJavaInheritanceAsAConfigCycle() {
        RepeatedPrototypeMappings.OverridingMapper mapper =
            Mappers.getMapper( RepeatedPrototypeMappings.OverridingMapper.class );
        RepeatedPrototypeMappings.ReverseHierarchyMapper inverted =
            Mappers.getMapper( RepeatedPrototypeMappings.ReverseHierarchyMapper.class );
        RepeatedPrototypeMappings.ClassConfigMapper classMapper =
            Mappers.getMapper( RepeatedPrototypeMappings.ClassConfigMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "override" );
        assertThat( inverted.map( source() ).paymentId ).isEqualTo( "descendant" );
        assertThat( inverted.map( null ) ).isNotNull();
        assertThat( classMapper.map( source() ).paymentId ).isEqualTo( "class" );
    }

    @ProcessorTest
    @WithClasses(RepeatedPrototypeMappings.class)
    void shouldNotRestoreAPrototypeImplementedByAnInheritedClassMethod() {
        RepeatedPrototypeMappings.InheritedImplementationMapper mapper =
            Mappers.getMapper( RepeatedPrototypeMappings.InheritedImplementationMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldOnlyConsiderOnePrototypeForTheSameGenericSubstitution() {
        GenericPrototypeMappings.SameTypesMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.SameTypesMapper.class );
        GenericPrototypeMappings.RawParentMapper raw =
            Mappers.getMapper( GenericPrototypeMappings.RawParentMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.named( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( raw.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldInheritNamedPrototypeFromExplicitlyReferencedGenericParent() {
        GenericPrototypeMappings.ExplicitMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.ExplicitMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldSelectTheRawPrototypeByNameWhenAnotherPrototypeAlsoMatches() {
        GenericPrototypeMappings.NamedRawPrototypeMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.NamedRawPrototypeMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldApplyGenericParentWhenTheSpecializationDoesNotMatch() {
        GenericPrototypeMappings.AutomaticMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.AutomaticMapper.class );
        DetailedSource detailed = new DetailedSource();
        detailed.id = "detail-id";
        detailed.paymentId = "other-id";

        DetailedTarget target = mapper.mapDetailed( detailed );
        assertThat( target.paymentId ).isEqualTo( "detail-id" );
        assertThat( mapper.reverseDetailed( target ).id ).isEqualTo( "detail-id" );
        assertThat( mapper.reverse( target ).id ).isEqualTo( "detail-id" );
        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldRespectAnOverrideOfTheExplicitlyReferencedGenericParent() {
        GenericPrototypeMappings.DetailedOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.DetailedOverrideMapper.class );
        GenericPrototypeMappings.NamedOverrideMapper named =
            Mappers.getMapper( GenericPrototypeMappings.NamedOverrideMapper.class );

        assertThat( mapper.map( new DetailedSource() ).paymentId ).isEqualTo( "specialized" );
        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( named.map( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldKeepAnUnrelatedOverloadWhenOverridingAGenericPrototype() {
        GenericPrototypeMappings.OverloadedMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.OverloadedMapper.class );

        assertThat( mapper.map( new DetailedSource() ).paymentId ).isEqualTo( "specialized" );
        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.map( new Merchant() ).paymentId ).isEqualTo( "merchant" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldPreferAnApplicableIntermediateOverrideOverItsOwnParent() {
        GenericPrototypeMappings.MultipleOverridesMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.MultipleOverridesMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "intermediate" );
        assertThat( mapper.map( new DetailedSource() ).paymentId ).isEqualTo( "final" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldSelectAnOverrideByTheDeclaredSourceAndResultTypes() {
        GenericPrototypeMappings.AssignableOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.AssignableOverrideMapper.class );
        GenericPrototypeMappings.CardSource card = new GenericPrototypeMappings.CardSource();
        card.id = "card-id";
        card.paymentId = "payment-id";

        assertThat( mapper.map( card ).paymentId ).isEqualTo( "specialized" );
        assertThat( mapper.toBase( card ).paymentId ).isEqualTo( "card-id" );
        assertThat( mapper.fromBase( card ).paymentId ).isEqualTo( "card-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldNotExposeTheErasedPrototypeThroughExtendsAlone() {
        GenericPrototypeMappings.JavaOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.JavaOverrideMapper.class );
        DetailedSource detailed = new DetailedSource();
        detailed.id = "detail-id";

        assertThat( mapper.map( detailed ).description ).isEqualTo( "detail-id" );
        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldSelectTheOverrideOrTheExplicitParentForInverseInheritance() {
        GenericPrototypeMappings.InverseOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.InverseOverrideMapper.class );
        GenericPrototypeMappings.NamedInverseOverrideMapper named =
            Mappers.getMapper( GenericPrototypeMappings.NamedInverseOverrideMapper.class );
        DetailedTarget target = new DetailedTarget();
        target.paymentId = "base-id";
        target.description = "detail-id";

        assertThat( mapper.reverseDetailed( target ).id ).isEqualTo( "detail-id" );
        assertThat( named.reverseDetailed( target ).id ).isEqualTo( "detail-id" );
        assertThat( mapper.reverse( target ).id ).isEqualTo( "base-id" );
        assertThat( named.reverse( target ).id ).isEqualTo( "base-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldConsiderPrototypesWithDifferentGenericParameterAndResultTypes() {
        GenericPrototypeMappings.DifferentTypesMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.DifferentTypesMapper.class );
        GenericPrototypeMappings.DifferentResultMapper resultMapper =
            Mappers.getMapper( GenericPrototypeMappings.DifferentResultMapper.class );

        assertThat( mapper.payment( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.merchant( merchant() ).paymentId ).isEqualTo( "merchant-id" );
        assertThat( resultMapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( resultMapper.other( source() ).paymentId ).isEqualTo( "source-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldSuppressOnlyTheOverriddenGenericSubstitution() {
        GenericPrototypeMappings.DifferentTypesOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.DifferentTypesOverrideMapper.class );
        GenericPrototypeMappings.MerchantFirstMapper merchantFirst =
            Mappers.getMapper( GenericPrototypeMappings.MerchantFirstMapper.class );

        assertThat( mapper.payment( source() ).paymentId ).isEqualTo( "override" );
        assertThat( mapper.merchant( merchant() ).paymentId ).isEqualTo( "merchant-id" );
        assertThat( merchantFirst.payment( source() ).paymentId ).isEqualTo( "override" );
        assertThat( merchantFirst.merchant( merchant() ).paymentId ).isEqualTo( "merchant-id" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldHonorAnOverrideFromAnotherConfigurationHierarchyInEitherOrder() {
        GenericPrototypeMappings.SameViewOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.SameViewOverrideMapper.class );
        GenericPrototypeMappings.BaseFirstMapper baseFirst =
            Mappers.getMapper( GenericPrototypeMappings.BaseFirstMapper.class );
        GenericPrototypeMappings.CovariantMapper covariant =
            Mappers.getMapper( GenericPrototypeMappings.CovariantMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "override" );
        assertThat( baseFirst.map( source() ).paymentId ).isEqualTo( "override" );
        assertThat( covariant.map( source() ).paymentId ).isEqualTo( "covariant" );
    }

    @ProcessorTest
    @WithClasses(GenericPrototypeMappings.class)
    void shouldNotRestoreAPrototypeOverriddenByADefaultMethod() {
        GenericPrototypeMappings.DefaultOverrideMapper mapper =
            Mappers.getMapper( GenericPrototypeMappings.DefaultOverrideMapper.class );
        GenericPrototypeMappings.BaseBeforeDefaultMapper baseFirst =
            Mappers.getMapper( GenericPrototypeMappings.BaseBeforeDefaultMapper.class );
        GenericPrototypeMappings.RawParentWithDefaultMapper rawParent =
            Mappers.getMapper( GenericPrototypeMappings.RawParentWithDefaultMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
        assertThat( baseFirst.map( source() ).paymentId ).isEqualTo( "payment-id" );
        assertThat( rawParent.map( source() ).paymentId ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses({ GenericPrototypeMappings.class, ErroneousGenericPrototypeMappings.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 39,
                messageRegExp = "More than one configuration prototype method is applicable.*template\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 49,
                messageRegExp = "More than one configuration prototype method is applicable.*template\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 68,
                messageRegExp = "More than one configuration prototype method is applicable.*template\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 80,
                messageRegExp = "More than one configuration prototype method is applicable.*" +
                    "template\\(.*PaymentSource source\\).*template\\(.*Object source\\)"
            ),
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 86,
                messageRegExp = "More than one configuration prototype method is applicable.*" +
                    "alternative\\(.*template\\("
            ),
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 98,
                messageRegExp = "More than one configuration prototype method is applicable.*" +
                    "template\\(.*PaymentSource source\\).*template\\(.*PaymentSource source\\)\\."
            ),
            @Diagnostic(
                type = ErroneousGenericPrototypeMappings.class,
                kind = Kind.ERROR,
                line = 100,
                messageRegExp = "More than one configuration prototype method is applicable.*" +
                    "template\\(.*PaymentSource source\\).*template\\(.*DetailedSource source\\)\\."
            )
        }
    )
    void shouldReportAmbiguousPrototypesAcrossGenericConfigurations() {
    }

    private PaymentSource source() {
        PaymentSource source = new PaymentSource();
        source.id = "source-id";
        source.paymentId = "payment-id";
        return source;
    }

    private Merchant merchant() {
        Merchant merchant = new Merchant();
        merchant.id = "merchant-id";
        merchant.paymentId = "other-id";
        return merchant;
    }

}
