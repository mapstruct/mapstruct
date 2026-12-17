/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.kotlin.noarg;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class KotlinKaptNoArgTest {

    @Test
    void shouldMapThroughPrimaryConstructor() {
        AddressEntity entity = AddressMapper.INSTANCE.toEntity( new AddressDto( "Sesame Street", "New York" ) );

        assertThat( entity.getStreet() ).isEqualTo( "Sesame Street" );
        assertThat( entity.getCity() ).isEqualTo( "New York" );
    }

    @Test
    void shouldMapIterableThroughPrimaryConstructor() {
        List<AddressEntity> entities = AddressMapper.INSTANCE.toEntities(
            Collections.singletonList( new AddressDto( "Sesame Street", "New York" ) )
        );

        assertThat( entities )
            .extracting( AddressEntity::getStreet, AddressEntity::getCity )
            .containsExactly( tuple( "Sesame Street", "New York" ) );
    }
}
