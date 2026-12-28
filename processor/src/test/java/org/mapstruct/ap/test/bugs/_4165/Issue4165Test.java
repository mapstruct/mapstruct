/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4165;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

@WithClasses(Issue4165Mapper.class)
@IssueKey("4165")
class Issue4165Test {

    @ProcessorTest
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = Issue4165Mapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 15,
                message = "Qualifier error. No method found annotated with @Named#value: [ doesNotExist ]. "
                    + "See https://mapstruct.org/faq/#qualifier for more info."
            )
        }
    )
    void shouldFailWhenConditionQualifiedByNameDoesNotMatch() {
    }
}
