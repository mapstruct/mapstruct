/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4182;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Raj Chhetri
 */
@IssueKey( "4182" )
@WithClasses( { Issue4182Mapper.class, Value.class } )
public class Issue4182Test {

    @ProcessorTest
    public void shouldIgnoreEqualsOverloadsWithNonDeclaredParameterType() {
        Value source = new Value();
        source.setName( "value" );
        Value target = new Value();

        Issue4182Mapper.INSTANCE.copy( source, target );

        assertThat( target.getName() ).isEqualTo( "value" );
    }
}
