/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._2941;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("2941")
@WithClasses(Issue2941Mapper.class)
class Issue2941Test {

    @ProcessorTest
    void shouldKeepImplicitNestedMappingWithMultipleSourceParameters() {
        Issue2941Mapper.Parent dto = new Issue2941Mapper.Parent();
        dto.child = new Issue2941Mapper.Child();
        dto.child.firstName = "John";

        Issue2941Mapper.Parent result = Issue2941Mapper.INSTANCE.map( dto, "Smith" );

        assertThat( result.child ).isNotNull();
        assertThat( result.child.firstName ).isEqualTo( "John" );
        assertThat( result.child.lastName ).isEqualTo( "Smith" );
    }
}
