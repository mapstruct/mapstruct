/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance.usage;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mapstruct.itest.mapperconfiginheritance.base.LibraryConfig;
import org.mapstruct.itest.mapperconfiginheritance.base.Payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MapperConfigInheritanceTest {

    @Test
    void shouldInheritFromAConfigurationInAJarAndAGeneratedConfiguration() {
        assertThat( LibraryConfig.class.getResource( "LibraryConfig.class" ).getProtocol() ).isEqualTo( "jar" );

        Payment payment = new Payment();
        payment.id = "source-id";
        payment.paymentId = "payment-id";

        DirectMapper direct = Mappers.getMapper( DirectMapper.class );
        DelayedMapper delayed = Mappers.getMapper( DelayedMapper.class );
        DirectGeneratedMapper generated = Mappers.getMapper( DirectGeneratedMapper.class );
        assertThat( direct.getClass().getSimpleName() ).isEqualTo( "InheritedDirectMapperImpl" );
        assertThat( delayed.getClass().getSimpleName() ).isEqualTo( "InheritedDelayedMapperImpl" );
        assertThat( generated.getClass().getSimpleName() ).isEqualTo( "InheritedDirectGeneratedMapperImpl" );
        assertThat( direct.map( payment ).paymentId ).isEqualTo( "converted:source-id" );
        assertThat( delayed.map( payment ).paymentId ).isEqualTo( "converted:source-id" );
        assertThat( generated.map( payment ).paymentId ).isEqualTo( "converted:source-id" );
        assertThatThrownBy( () -> Class.forName( DelayedMapper.class.getName() + "Impl" ) )
            .isInstanceOf( ClassNotFoundException.class );
    }

    @Test
    void shouldInheritPrototypeFromGeneratedConfigurationSupertype() {
        Payment payment = new Payment();
        payment.id = "source-id";
        payment.paymentId = "payment-id";

        DelayedSupertypeMapper mapper = Mappers.getMapper( DelayedSupertypeMapper.class );
        assertThat( mapper.map( payment ).paymentId ).isEqualTo( "source-id" );
    }
}
