/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.WithJSpecify;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

/**
 * Pins the null handling of property assignments. Some fixtures show known bugs, see the comments in the mappers.
 */
class NullHandlingTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses(PlainNullHandlingMapper.class)
    void plain() {
        generatedSource.addComparisonToFixtureFor( PlainNullHandlingMapper.class );
    }

    @ProcessorTest
    @WithClasses(CollectionNullHandlingMapper.class)
    void collection() {
        generatedSource.addComparisonToFixtureFor( CollectionNullHandlingMapper.class );
    }

    @ProcessorTest
    @WithClasses(AdderNullHandlingMapper.class)
    void adder() {
        generatedSource.addComparisonToFixtureFor( AdderNullHandlingMapper.class );
    }

    @ProcessorTest
    @WithClasses(ConditionNullHandlingMapper.class)
    void condition() {
        generatedSource.addComparisonToFixtureFor( ConditionNullHandlingMapper.class );
    }

    @ProcessorTest
    @WithJSpecify
    @WithClasses(JSpecifyNullHandlingMapper.class)
    void jSpecify() {
        generatedSource.addComparisonToFixtureFor( JSpecifyNullHandlingMapper.class );
    }
}
