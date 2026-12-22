/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3435;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("3435")
@WithClasses(Issue3435Mapper.class)
class Issue3435Test {

    /**
     * Takes more than a minute when shared supertypes are visited once per path through the type hierarchy.
     */
    @ProcessorTest
    void shouldCompileFastWithGenericMethodsAndSharedSupertypes() {
        Issue3435Mapper.Source source = new Issue3435Mapper.Source( new Issue3435Mapper.SourceReference<>( 42L ) );

        Issue3435Mapper.Target target = Issue3435Mapper.INSTANCE.map( source );

        assertThat( target.getReference().id() ).isEqualTo( 42L );
    }
}
