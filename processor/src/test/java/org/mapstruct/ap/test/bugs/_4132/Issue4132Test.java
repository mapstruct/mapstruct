/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4132;

import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.Compiler;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class Issue4132Test {

    @WithClasses( Issue4132Mapper.class )
    @ProcessorTest(Compiler.ECLIPSE)
    void eclipseTest() {
        Issue4132Mapper mapper = Mappers.getMapper( Issue4132Mapper.class );
       assertThat( mapper.getClass().getProtectionDomain().getCodeSource().getLocation().toString() )
               .contains( "eclipseTest_eclipse" );
    }

    @WithClasses( Issue4132Mapper.class )
    @ProcessorTest(Compiler.JDK)
    void jdkTest() {
        Issue4132Mapper mapper = Mappers.getMapper( Issue4132Mapper.class );
        assertThat( mapper.getClass().getProtectionDomain().getCodeSource().getLocation().toString() )
                .contains( "jdkTest_jdk" );
    }
}
