/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3819;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses(Issue3819Mapper.class)
@IssueKey("3819")
class Issue3819Test {

    @ProcessorTest
    void shouldApplyDefaultValueWhenSourceParameterIsNull() {
        Issue3819Mapper mapper = Mappers.getMapper( Issue3819Mapper.class );

        Issue3819Mapper.StringHolder holder = new Issue3819Mapper.StringHolder();
        holder.setValue( "initial" );

        mapper.toStringProperty( null, holder );
        assertThat( holder.getValue() ).isEqualTo( "" );
    }
}
