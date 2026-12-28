/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import java.lang.reflect.Modifier;
import java.util.Arrays;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.test.mapperconfig.ChainedPaymentMappings.Payment;
import org.mapstruct.ap.test.mapperconfig.ChainedPaymentMappings.PaymentDto;
import org.mapstruct.ap.test.mapperconfig.DirectConfigMappings.DirectMapper;
import org.mapstruct.ap.test.mapperconfig.DirectConfigMappings.JavaChildMapper;
import org.mapstruct.ap.test.mapperconfig.DirectConfigMappings.PlainMapper;
import org.mapstruct.ap.test.mapperconfig.DirectConfigMappings.VoidConfigMapper;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentRootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.ProcessorOption;
import org.mapstruct.ap.testutil.runner.GeneratedSource;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IssueKey("263")
class MapperConfigInheritanceTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, PaymentRootConfig.class, DirectConfigMappings.class })
    void shouldUseDirectConfiguration() {
        DirectMapper mapper = Mappers.getMapper( DirectMapper.class );

        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( mapper.map( null ) ).isNotNull();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, PaymentRootConfig.class, DirectConfigMappings.class })
    void shouldInheritPrototypesThroughJavaSuperinterfaces() {
        JavaChildMapper mapper = Mappers.getMapper( JavaChildMapper.class );

        PaymentTarget mapped = mapper.map( source() );
        assertThat( mapped.paymentId ).isEqualTo( "source-id" );
        assertThat( mapped.description ).isEqualTo( "detail" );
        assertThat( mapper.map( null ) ).isNull();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, PaymentRootConfig.class, DirectConfigMappings.class })
    void shouldKeepMappersWithoutConfigurationIndependent() {
        PlainMapper plainMapper = Mappers.getMapper( PlainMapper.class );
        VoidConfigMapper voidMapper = Mappers.getMapper( VoidConfigMapper.class );

        assertThat( plainMapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
        assertThat( voidMapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
        assertThat( plainMapper.map( null ) ).isNull();
        assertThat( voidMapper.map( null ) ).isNull();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, PaymentRootConfig.class, ChainedOptionsMappings.class })
    void shouldUseOptionsFromThreeConfigurationsAndKeepBranchesIndependent() {
        ChainedOptionsMappings.InheritedMapper inheritedMapper =
            Mappers.getMapper( ChainedOptionsMappings.InheritedMapper.class );
        ChainedOptionsMappings.ChildOverrideMapper childOverrideMapper =
            Mappers.getMapper( ChainedOptionsMappings.ChildOverrideMapper.class );
        ChainedOptionsMappings.LocalOverrideMapper localOverrideMapper =
            Mappers.getMapper( ChainedOptionsMappings.LocalOverrideMapper.class );
        ChainedOptionsMappings.NoParentMapper noParentMapper =
            Mappers.getMapper( ChainedOptionsMappings.NoParentMapper.class );

        assertThat( inheritedMapper.map( null ) ).isNotNull();
        assertThat( childOverrideMapper.map( null ) ).isNull();
        assertThat( localOverrideMapper.map( null ) ).isNull();
        assertThat( noParentMapper.map( null ) ).isNull();
        assertThat( Modifier.isPublic( inheritedMapper.getClass().getModifiers() ) ).isFalse();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, PaymentRootConfig.class, ChainedOptionsMappings.class })
    void shouldResetAutomaticInheritanceWithExplicitStrategyOnChild() {
        ChainedOptionsMappings.AutomaticMapper automatic =
            Mappers.getMapper( ChainedOptionsMappings.AutomaticMapper.class );
        ChainedOptionsMappings.ExplicitMapper explicit =
            Mappers.getMapper( ChainedOptionsMappings.ExplicitMapper.class );

        assertThat( automatic.map( source() ).paymentId ).isEqualTo( "source-id" );
        assertThat( explicit.map( source() ).paymentId ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ChainedNullMappings.class })
    void shouldResolveNullStrategiesAtEachConfigurationLevel() {
        ChainedNullMappings.InheritedMapper inherited = Mappers.getMapper( ChainedNullMappings.InheritedMapper.class );
        ChainedNullMappings.GeneralOverrideMapper general =
            Mappers.getMapper( ChainedNullMappings.GeneralOverrideMapper.class );
        ChainedNullMappings.SpecificOverrideMapper specific =
            Mappers.getMapper( ChainedNullMappings.SpecificOverrideMapper.class );
        ChainedNullMappings.LocalOverrideMapper local =
            Mappers.getMapper( ChainedNullMappings.LocalOverrideMapper.class );

        assertThat( inherited.mapList( null ) ).isEmpty();
        assertThat( inherited.mapMap( null ) ).isEmpty();
        assertThat( general.mapList( null ) ).isNull();
        assertThat( general.mapMap( null ) ).isNull();
        assertThat( specific.mapList( null ) ).isEmpty();
        assertThat( specific.mapMap( null ) ).isNull();
        assertThat( local.mapList( null ) ).isEmpty();
        assertThat( local.mapMap( null ) ).isNull();
        assertThat( local.localMap( null ) ).isEmpty();
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, ChainedNullMappings.class })
    void shouldHonorMethodAndPropertyOverridesOfInheritedNullStrategy() {
        ChainedNullMappings.InheritedMapper mapper = Mappers.getMapper( ChainedNullMappings.InheritedMapper.class );
        PaymentSource source = new PaymentSource();
        PaymentTarget target = new PaymentTarget();
        target.paymentId = "existing-id";
        target.description = "existing-description";

        mapper.update( source, target );
        assertThat( target.paymentId ).isEqualTo( "existing-id" );
        assertThat( target.description ).isEqualTo( "existing-description" );

        mapper.updateWithOverrides( source, target );
        assertThat( target.paymentId ).isEmpty();
        assertThat( target.description ).isNull();
    }

    @ProcessorTest
    @WithClasses(ChainedPaymentMappings.class)
    void shouldCombineOptionsFromTheEntireChain() {
        ChainedPaymentMappings.PaymentMapper inherited =
            Mappers.getMapper( ChainedPaymentMappings.PaymentMapper.class );
        ChainedPaymentMappings.FlatMapper flat = Mappers.getMapper( ChainedPaymentMappings.FlatMapper.class );
        Payment payment = newPayment();

        assertPayment( inherited.map( payment ) );
        assertPayment( flat.map( payment ) );
        generatedSource.forMapper( ChainedPaymentMappings.PaymentMapper.class ).content()
            .doesNotContain( "date = \"" )
            .containsOnlyOnce( "import java.util.Locale;" )
            .containsOnlyOnce( "import java.util.Objects;" )
            .containsOnlyOnce( "new ChainedPaymentMappings.CurrencyMapper()" );
    }

    @ProcessorTest
    @WithClasses(ChainedBuilderMappings.class)
    void shouldUseTheNearestExplicitBuilderConfiguration() {
        ChainedBuilderMappings.InheritedMapper inherited =
            Mappers.getMapper( ChainedBuilderMappings.InheritedMapper.class );
        ChainedBuilderMappings.OverrideMapper overridden =
            Mappers.getMapper( ChainedBuilderMappings.OverrideMapper.class );
        ChainedBuilderMappings.Source source = new ChainedBuilderMappings.Source();
        source.value = "value";

        assertThat( inherited.map( source ).buildMethod ).isEqualTo( "finish" );
        assertThat( overridden.map( source ).buildMethod ).isEqualTo( "build" );
        assertThat( overridden.map( source ).value ).isEqualTo( "value" );
    }

    @ProcessorTest
    @WithClasses({ PaymentSource.class, PaymentTarget.class, NamedChainedMapper.class })
    // See DestinationPackageNameTest: Eclipse cannot create a package after probing it for JSpecify.
    @ProcessorOption(name = "mapstruct.disableJSpecify", value = "true")
    void shouldUseInheritedImplementationNameAndPackage() {
        NamedChainedMapper mapper = Mappers.getMapper( NamedChainedMapper.class );

        assertThat( mapper.getClass().getName() )
            .isEqualTo( "org.mapstruct.ap.test.mapperconfig.generated.ConfiguredNamedChainedMapper" );
        assertThat( mapper.map( source() ).paymentId ).isEqualTo( "payment-id" );
    }

    @ProcessorTest
    @WithClasses(ChainedStrategyMappings.class)
    void shouldInheritNullCheckAndExceptionStrategies() {
        ChainedStrategyMappings.StrategyMapper mapper =
            Mappers.getMapper( ChainedStrategyMappings.StrategyMapper.class );

        assertThat( mapper.map( new ChainedStrategyMappings.Source() ).value ).isEqualTo( "initial" );
        assertThat( mapper.map( ChainedStrategyMappings.SourceValue.KNOWN ) )
            .isEqualTo( ChainedStrategyMappings.TargetValue.KNOWN );
        assertThatThrownBy( () -> mapper.map( ChainedStrategyMappings.SourceValue.UNKNOWN ) )
            .isInstanceOf( ChainedStrategyMappings.MappingException.class );
        assertThat( mapper.map( new ChainedStrategyMappings.Car() ) )
            .isInstanceOf( ChainedStrategyMappings.CarDto.class );
        assertThatThrownBy( () -> mapper.map( new ChainedStrategyMappings.UnknownVehicle() ) )
            .isInstanceOf( ChainedStrategyMappings.MappingException.class );
    }

    @ProcessorTest
    @WithClasses(ChainedStrategyMappings.class)
    void shouldHonorInheritedMappingControl() {
        ChainedStrategyMappings.CloneMapper mapper = Mappers.getMapper( ChainedStrategyMappings.CloneMapper.class );
        ChainedStrategyMappings.Node source = new ChainedStrategyMappings.Node();
        source.leaf = new ChainedStrategyMappings.Leaf();
        source.leaf.value = "value";

        ChainedStrategyMappings.Node cloned = mapper.copy( source );
        assertThat( cloned.leaf ).isNotSameAs( source.leaf );
        assertThat( cloned.leaf.value ).isEqualTo( "value" );
    }

    private Payment newPayment() {
        Payment payment = new Payment();
        payment.id = "source-id";
        payment.paymentId = "payment-id";
        payment.currency = new ChainedPaymentMappings.Currency();
        payment.currency.value = "EUR";
        payment.amount = new ChainedPaymentMappings.Amount();
        payment.amount.value = "12";
        payment.note = new ChainedPaymentMappings.Note();
        payment.note.value = "note";
        payment.detail = new ChainedPaymentMappings.Detail();
        payment.detail.value = "detail";
        payment.tags = Arrays.asList( "first", "second" );
        return payment;
    }

    private void assertPayment(PaymentDto payment) {
        assertThat( payment.paymentId ).isEqualTo( "source-id" );
        assertThat( payment.currency.value ).isEqualTo( "currency:EUR" );
        assertThat( payment.amount.value ).isEqualTo( "amount:12" );
        assertThat( payment.note.value ).isEqualTo( "note:note" );
        assertThat( payment.detail.value ).isEqualTo( "detail" );
        assertThat( payment.label ).isEqualTo( "en" );
        assertThat( payment.getTags() ).containsExactly( "first", "second" );
        assertThat( payment.adderCalls() ).isEqualTo( 2 );
    }

    private PaymentSource source() {
        PaymentSource source = new PaymentSource();
        source.id = "source-id";
        source.paymentId = "payment-id";
        source.description = "source-description";
        return source;
    }

}
