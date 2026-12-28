/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4225;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.WithJSpecify;
import org.mapstruct.ap.testutil.runner.Compiler;

@WithJSpecify
@IssueKey( "4225" )
class Issue4225Test {

    @ProcessorTest(Compiler.JDK)
    @WithClasses( { Issue4225Mapper.class } )
    void shouldCompile() {

    }
}
