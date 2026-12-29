/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.WithJSpecify;

/**
 * The default value takes precedence over the strategy. The types needed by the strategy are still imported, and
 * default expressions can depend on that. The tests only check that the generated code compiles.
 */
class NullHandlingImportTest {

    @ProcessorTest
    @WithClasses(ExistingCollectionImportMapper.class)
    void existingCollection() {
    }

    @ProcessorTest
    @WithClasses(ImmutableCollectionImportMapper.class)
    void immutableCollection() {
    }

    @ProcessorTest
    @WithJSpecify
    @WithClasses(NonNullParameterCollectionImportMapper.class)
    void nonNullParameterCollection() {
    }

    @ProcessorTest
    @WithClasses(OverloadedSetterImportMapper.class)
    void overloadedSetter() {
    }
}
