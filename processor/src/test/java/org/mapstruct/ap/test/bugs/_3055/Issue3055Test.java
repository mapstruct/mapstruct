/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3055;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.FallbackTarget;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.OtherSubSource;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.Source;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.SubSource;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.SubTarget;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.Target;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Guman Pratap Singh
 */
@IssueKey("3055")
@WithClasses(Issue3055Mapper.class)
public class Issue3055Test {

    @ProcessorTest
    public void shouldNotRequireExhaustiveStrategyIfSourceTypeIsMapped() {
        Target subTarget = Issue3055Mapper.INSTANCE.map( new SubSource( "sub" ) );
        assertThat( subTarget ).isInstanceOf( SubTarget.class );
        assertThat( subTarget.getValue() ).isEqualTo( "sub" );

        Target fallbackTarget = Issue3055Mapper.INSTANCE.map( new Source( "source" ) );
        assertThat( fallbackTarget ).isInstanceOf( FallbackTarget.class );
        assertThat( fallbackTarget.getValue() ).isEqualTo( "source" );

        Target otherTarget = Issue3055Mapper.INSTANCE.map( new OtherSubSource( "other" ) );
        assertThat( otherTarget ).isInstanceOf( FallbackTarget.class );
        assertThat( otherTarget.getValue() ).isEqualTo( "other" );

        assertThat( Issue3055Mapper.INSTANCE.map( null ) ).isNull();
    }

    @ProcessorTest
    @WithClasses(ErroneousIssue3055Mapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(type = ErroneousIssue3055Mapper.class,
            kind = Kind.ERROR,
            line = 21,
            message = "The return type Issue3055Mapper.Target is an abstract class or interface. "
                + "Provide a non abstract / non interface result type or a factory method.")
    )
    public void shouldRequireExhaustiveStrategyForSeveralSourceParameters() {
    }
}
