/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4180;

import org.mapstruct.ap.test.bugs._4180.Issue4180Mapper.Source1;
import org.mapstruct.ap.test.bugs._4180.Issue4180Mapper.Source2;
import org.mapstruct.ap.test.bugs._4180.Issue4180Mapper.Target;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey( "4180" )
@WithClasses( Issue4180Mapper.class )
public class Issue4180Test {

    @ProcessorTest
    public void shouldNotThrowNpeWhenSourceParameterUsedByConstructorAndPropertyMappingsIsNull() {
        Target target = Issue4180Mapper.INSTANCE.map( new Source1(), null );

        assertThat( target.a ).isEqualTo( "da" );
        assertThat( target.b ).isNull();
    }

    @ProcessorTest
    public void shouldMapBothPropertiesWhenSourceParameterIsPresent() {
        Source2 source2 = new Source2();
        source2.b = "value";

        Target target = Issue4180Mapper.INSTANCE.map( new Source1(), source2 );

        assertThat( target.a ).isEqualTo( "value" );
        assertThat( target.b ).isEqualTo( "value" );
    }
}
