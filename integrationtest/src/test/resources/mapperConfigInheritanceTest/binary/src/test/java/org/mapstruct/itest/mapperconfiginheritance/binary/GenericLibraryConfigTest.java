/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance.binary;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mapstruct.itest.mapperconfiginheritance.base.GenericLibraryConfig;
import org.mapstruct.itest.mapperconfiginheritance.base.Payment;

import static org.assertj.core.api.Assertions.assertThat;

class GenericLibraryConfigTest {

    @Test
    void shouldInheritPrototypeFromGenericParentInJar() {
        assertThat( GenericLibraryConfig.class.getResource( "GenericLibraryConfig.class" ).getProtocol() )
            .isEqualTo( "jar" );

        Payment source = new Payment();
        source.id = "source-id";
        source.paymentId = "payment-id";

        PaymentMapper mapper = Mappers.getMapper( PaymentMapper.class );
        assertThat( mapper.map( source ).paymentId ).isEqualTo( "source-id" );
    }
}
