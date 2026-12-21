/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.forged;

import java.util.Arrays;
import java.util.List;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

@IssueKey( "2546" )
@WithClasses( NestedListMapper.class )
public class NestedListMappingTest {

    @ProcessorTest
    public void shouldConvertInnerElementsAndPreserveNullLists() {
        List<List<String>> values = Arrays.asList( Arrays.asList( "1", "2" ), null );
        List<List<Long>> result = NestedListMapper.INSTANCE.map( values );

        assertThat( result.get( 0 ) ).containsExactly( 1L, 2L );
        assertThat( result.get( 1 ) ).isNull();
        assertThat( NestedListMapper.INSTANCE.mapCube( singletonList( values ) ) )
            .isEqualTo( singletonList( Arrays.asList( Arrays.asList( 1, 2 ), null ) ) );
    }
}
