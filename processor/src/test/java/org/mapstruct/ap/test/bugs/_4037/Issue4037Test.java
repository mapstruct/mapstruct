/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4037;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("4037")
@WithClasses(Issue4037Mapper.class)
class Issue4037Test {

    @ProcessorTest
    void conditionShouldNotBeAppliedToOtherSourceParameter() {
        Issue4037Mapper.Target target = Issue4037Mapper.INSTANCE.map(
            new Issue4037Mapper.Source( new Issue4037Mapper.Info( 123, "US" ) ),
            ""
        );

        assertThat( target.getBrowserId() ).isEqualTo( 123 );
        assertThat( target.getCountry() ).isEqualTo( "US" );

        target = Issue4037Mapper.INSTANCE.map(
            new Issue4037Mapper.Source( new Issue4037Mapper.Info( 123, " " ) ),
            "slot"
        );

        assertThat( target.getBrowserId() ).isEqualTo( 123 );
        assertThat( target.getCountry() ).isNull();
        assertThat( target.getSlotId() ).isEqualTo( "slot" );
    }
}
