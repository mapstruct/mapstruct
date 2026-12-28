/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4184;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses(Issue4184Mapper.class)
@IssueKey("4184")
class Issue4184Test {

    @ProcessorTest
    void shouldApplyConditionExpressionForNestedUpdateMapping() {
        Issue4184Mapper mapper = Mappers.getMapper( Issue4184Mapper.class );

        Issue4184Mapper.Target pedestrianTarget = new Issue4184Mapper.Target();
        mapper.update( new Issue4184Mapper.Source( true, "IGNORED" ), pedestrianTarget );
        assertThat( pedestrianTarget.getVehicle() ).isNull();

        Issue4184Mapper.Target driverTarget = new Issue4184Mapper.Target();
        mapper.update( new Issue4184Mapper.Source( false, "DL-01-1234" ), driverTarget );
        assertThat( driverTarget.getVehicle() ).isNotNull();
        assertThat( driverTarget.getVehicle().getPlate() ).isEqualTo( "DL-01-1234" );
    }
}
