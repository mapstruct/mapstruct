/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

@IssueKey("3303")
class InvalidMapKeyMappingTest {

    @ProcessorTest
    @WithClasses(ErroneousMapKeyMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(type = ErroneousMapKeyMapper.class, kind = Kind.ERROR, line = 16,
                message = "Invalid map key 'not-a-long' for type java.lang.Long."),
            @Diagnostic(type = ErroneousMapKeyMapper.class, kind = Kind.ERROR, line = 20, alternativeLine = 21,
                message = "Source map key '1' is mapped more than once.")
        }
    )
    void shouldRejectInvalidAndDuplicateSourceKeys() {
    }

    @ProcessorTest
    @WithClasses(ErroneousNonMapKeyMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(type = ErroneousNonMapKeyMapper.class, kind = Kind.ERROR, line = 17,
            message = "@MapKeyMapping can only be used on map-to-map mapping methods.")
    )
    void shouldRejectMapKeyMappingsOnNonMapMethods() {
    }
}
