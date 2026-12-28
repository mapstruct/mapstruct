/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4145;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses(Issue4145Mapper.class)
@IssueKey("4145")
class Issue4145Test {

    @ProcessorTest
    void shouldUseAdderWithExpressionAndConstant() {
        Issue4145Mapper mapper = Mappers.getMapper( Issue4145Mapper.class );

        Issue4145Mapper.Target exprTarget = mapper.mapExpression( new Issue4145Mapper.Source() );
        assertThat( exprTarget.getList() ).containsExactly( "test2" );

        Issue4145Mapper.Target constTarget = mapper.mapConstant( new Issue4145Mapper.Source() );
        assertThat( constTarget.getList() ).containsExactly( "testConstant" );
    }
}
