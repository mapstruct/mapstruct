/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.Collections;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

@IssueKey("3303")
@WithClasses(TypedMapKeyMapper.class)
class TypedMapKeyMappingTest {

    @ProcessorTest
    void shouldMapEnumConstants() {
        assertThat( TypedMapKeyMapper.INSTANCE.enums( Collections.singletonMap( TypedMapKeyMapper.Key.FIRST, "a" ) ) )
            .containsExactly( entry( TypedMapKeyMapper.Key.SECOND, "a" ) );
    }

    @ProcessorTest
    void shouldMapBoxedNumbers() {
        assertThat( TypedMapKeyMapper.INSTANCE.numbers( Collections.singletonMap( (byte) 1, "a" ) ) )
            .containsExactly( entry( (short) 10, "a" ) );
        assertThat( TypedMapKeyMapper.INSTANCE.decimals( Collections.singletonMap( 1.5F, "a" ) ) )
            .containsExactly( entry( 2.5D, "a" ) );
    }

    @ProcessorTest
    void shouldMapBooleansAndCharacters() {
        assertThat( TypedMapKeyMapper.INSTANCE.booleans( Collections.singletonMap( true, "a" ) ) )
            .containsExactly( entry( false, "a" ) );
        assertThat( TypedMapKeyMapper.INSTANCE.characters( Collections.singletonMap( '\'', "a" ) ) )
            .containsExactly( entry( '\n', "a" ) );
    }
}
