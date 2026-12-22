/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3432;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Filip Hrisafov
 */
@IssueKey("3432")
class Issue3432Test {

    @ProcessorTest
    @WithClasses(Issue3432Mapper.class)
    void shouldNotSelectMethodReturningSupertypeOfBoxedTarget() {
        Issue3432Mapper.Target target = Issue3432Mapper.INSTANCE.map( new Issue3432Mapper.Source( "42" ) );

        assertThat( target.getValue() ).isEqualTo( 42 );
    }

    @ProcessorTest
    @WithClasses(ErroneousIssue3432Mapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = ErroneousIssue3432Mapper.class,
            kind = javax.tools.Diagnostic.Kind.ERROR,
            line = 16,
            message = "Can't map property \"Object value\" to \"int value\". " +
                "Consider to declare/implement a mapping method: \"int map(Object value)\"."
        )
    )
    void shouldReportUnmappablePropertyWhenMethodReturnsSupertypeOfBoxedTarget() {
    }
}
