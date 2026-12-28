/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4038;

import java.util.Arrays;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey( "4038" )
@WithClasses( {
    Issue4038Mapper.class,
    Source.class,
    TargetBean.class,
    TargetWithBuilder.class,
    TargetWithGetterOnly.class
} )
class Issue4038Test {

    @ProcessorTest
    void shouldUseAdderOnlyForMatchingPropertyOnBean() {
        Source source = createSource();

        TargetBean target = Issue4038Mapper.INSTANCE.mapBean( source );

        assertThat( target.getItems() ).containsExactly( "item1", "item2" );
        assertThat( target.getMoreItems() ).containsExactly( "more1", "more2" );
        assertThat( target.getTeeth() ).containsExactly( 1, 2 );
        assertThat( target.getMoreTeeth() ).containsExactly( 3, 4 );

        assertThat( target.isItemAdderCalled() ).isTrue();
        assertThat( target.isItemsSetterCalled() ).isFalse();
        assertThat( target.isMoreItemsSetterCalled() ).isTrue();
        assertThat( target.isTeethAdderCalled() ).isTrue();
        assertThat( target.isMoreTeethSetterCalled() ).isTrue();
    }

    @ProcessorTest
    void shouldUseAdderOnlyForMatchingPropertyOnBuilder() {
        Source source = createSource();

        TargetWithBuilder target = Issue4038Mapper.INSTANCE.mapBuilder( source );

        assertThat( target.getItems() ).containsExactly( "item1", "item2" );
        assertThat( target.getMoreItems() ).containsExactly( "more1", "more2" );
    }

    @ProcessorTest
    void shouldUseGetterWhenSecondCollectionPropertyHasNoMatchingAdder() {
        Source source = createSource();

        TargetWithGetterOnly target = Issue4038Mapper.INSTANCE.mapGetterOnly( source );

        assertThat( target.getItems() ).containsExactly( "item1", "item2" );
        assertThat( target.getMoreItems() ).containsExactly( "more1", "more2" );
    }

    private Source createSource() {
        Source source = new Source();
        source.setItems( Arrays.asList( "item1", "item2" ) );
        source.setMoreItems( Arrays.asList( "more1", "more2" ) );
        source.setTeeth( Arrays.asList( 1, 2 ) );
        source.setMoreTeeth( Arrays.asList( 3, 4 ) );
        return source;
    }
}
