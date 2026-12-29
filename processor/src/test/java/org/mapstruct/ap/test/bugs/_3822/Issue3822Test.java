/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3822;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;
import org.mapstruct.ap.testutil.runner.Compiler;

@IssueKey("3822")
@WithClasses(Issue3822Mapper.class)
class Issue3822Test {

    @ProcessorTest(Compiler.JDK)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = Issue3822Mapper.class,
            kind = Kind.ERROR,
            line = 16,
            messageRegExp = "Unmapped target property:.*anotherOne.*"
        )
    )
    void reportsUnmappedNestedTargetProperty() {
    }
}
