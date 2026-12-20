/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3552;

import java.util.Collections;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("3552")
@WithClasses(Issue3552Mapper.class)
class Issue3552Test {

    @ProcessorTest
    void shouldResetCollectionOnBuilderWithoutGetter() {
        Issue3552Mapper.Builder builder = new Issue3552Mapper.Builder().photos( Collections.singletonList( "old" ) );

        Issue3552Mapper.INSTANCE.update( new Issue3552Mapper.Source(), builder );

        assertThat( builder.build() ).isNull();
    }

    @ProcessorTest
    void shouldRetainCollectionWhenIgnoringNull() {
        Issue3552Mapper.Builder builder = new Issue3552Mapper.Builder().photos( Collections.singletonList( "old" ) );

        Issue3552Mapper.INSTANCE.updateIgnoringNull( new Issue3552Mapper.Source(), builder );

        assertThat( builder.build() ).containsExactly( "old" );
    }
}
