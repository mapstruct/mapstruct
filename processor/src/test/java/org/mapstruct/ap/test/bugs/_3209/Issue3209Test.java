/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3209;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("3209")
@WithClasses(Issue3209Mapper.class)
class Issue3209Test {

    @ProcessorTest
    void conditionShouldBeAppliedToPropertyAndNotToSourceParameter() {
        Issue3209Mapper.ParentDto parent = Issue3209Mapper.INSTANCE.map(
            new Issue3209Mapper.Parent( true, "parent", new Issue3209Mapper.Child( false, "child" ) )
        );

        assertThat( parent.getName() ).isEqualTo( "parent" );
        assertThat( parent.getChild() ).isNull();

        parent = Issue3209Mapper.INSTANCE.map(
            new Issue3209Mapper.Parent( false, "parent", new Issue3209Mapper.Child( true, "child" ) )
        );

        assertThat( parent.getName() ).isEqualTo( "parent" );
        assertThat( parent.getChild() ).isNotNull();
        assertThat( parent.getChild().getValue() ).isEqualTo( "child" );
    }
}
