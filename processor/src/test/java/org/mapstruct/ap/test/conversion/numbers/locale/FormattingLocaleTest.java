/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion.numbers.locale;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

@IssueKey("3628")
@WithClasses({
    Source.class,
    Target.class
})
class FormattingLocaleTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses(LocaleWithWhitespaceMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.SUCCEEDED,
        diagnostics = {
            @Diagnostic(type = LocaleWithWhitespaceMapper.class,
                kind = javax.tools.Diagnostic.Kind.WARNING,
                line = 22,
                message = "The locale \" de \" has whitespaces, using trimmed locale \"de\" instead."),
            @Diagnostic(type = LocaleWithWhitespaceMapper.class,
                kind = javax.tools.Diagnostic.Kind.WARNING,
                line = 25,
                message = "The locale \"de \" has whitespaces, using trimmed locale \"de\" instead."),
            @Diagnostic(type = LocaleWithWhitespaceMapper.class,
                kind = javax.tools.Diagnostic.Kind.WARNING,
                line = 28,
                message = "The locale \" de\" has whitespaces, using trimmed locale \"de\" instead.")
        }
    )
    void shouldTrimLocale() {
        Target target = LocaleWithWhitespaceMapper.INSTANCE.map( new Source( 1234.5 ) );
        assertThat( target.getPrice() ).isEqualTo( "1.234,50" );

        assertThat( LocaleWithWhitespaceMapper.INSTANCE.map( Arrays.asList( 1234.5, 0.5 ) ) )
            .containsExactly( "1.234,50", "0,50" );

        Map<String, String> prices = LocaleWithWhitespaceMapper.INSTANCE.map( Collections.singletonMap( 1234.5, 0.5 ) );
        assertThat( prices ).containsExactly( entry( "1.234,50", "0,50" ) );
    }

    @ProcessorTest
    @WithClasses(EmptyLocaleMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.SUCCEEDED,
        diagnostics = {
            @Diagnostic(type = EmptyLocaleMapper.class,
                kind = javax.tools.Diagnostic.Kind.WARNING,
                line = 25,
                message = "The locale \" \" has whitespaces, using trimmed locale \"\" instead.")
        }
    )
    void shouldUseRootLocaleForEmptyLocale() {
        generatedSource.forMapper( EmptyLocaleMapper.class )
            .content()
            .contains( "Locale.forLanguageTag( \"\" )" );

        Target target = EmptyLocaleMapper.INSTANCE.map( new Source( 1234.5 ) );
        assertThat( target.getPrice() ).isEqualTo( "1,234.50" );

        assertThat( EmptyLocaleMapper.INSTANCE.map( Arrays.asList( 1234.5, 0.5 ) ) )
            .containsExactly( "1,234.50", "0.50" );

        Map<String, String> prices = EmptyLocaleMapper.INSTANCE.map( Collections.singletonMap( 1234.5, 0.5 ) );
        assertThat( prices ).containsExactly( entry( "1,234.50", "0.50" ) );
    }

    @ProcessorTest
    @WithClasses(ErroneousLocaleMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(type = ErroneousLocaleMapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 19,
                message = "Given locale \"de_CH\" is not a well-formed IETF BCP 47 language tag. " +
                    "Did you mean \"de-CH\"?"),
            @Diagnostic(type = ErroneousLocaleMapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 22,
                message = "Given locale \"de@CH\" is not a well-formed IETF BCP 47 language tag, " +
                    "such as \"de\" or \"de-CH\"."),
            @Diagnostic(type = ErroneousLocaleMapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 25,
                message = "Given locale \"de CH\" is not a well-formed IETF BCP 47 language tag, " +
                    "such as \"de\" or \"de-CH\".")
        }
    )
    void shouldReportMalformedLocale() {
    }
}
