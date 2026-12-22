/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3342;

import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Stream;
import javax.tools.Diagnostic.Kind;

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
@IssueKey("3342")
@WithClasses(ItemsWrapper.class)
class Issue3342Test {

    @ProcessorTest
    @WithClasses(Issue3342Mapper.class)
    void shouldMapIterableParameterToProperty() {
        Issue3342Mapper mapper = Issue3342Mapper.INSTANCE;

        assertThat( mapper.fromCollection( Arrays.asList( "a", "b" ) ).getItems() ).containsExactly( "a", "b" );
        assertThat( mapper.fromCollectionWithImplicitSource( Arrays.asList( "a", "b" ) ).getItems() )
            .containsExactly( "a", "b" );
        assertThat( mapper.fromCollectionWithoutMapping( Arrays.asList( "a", "b" ) ).getItems() )
            .containsExactly( "a", "b" );
        assertThat( mapper.fromStream( Stream.of( "a", "b" ) ).getItems() ).containsExactly( "a", "b" );
        assertThat( mapper.fromCollection( null ) ).isNull();

        ItemsWrapper wrapper = new ItemsWrapper();
        mapper.update( wrapper, Collections.singletonList( "c" ) );
        assertThat( wrapper.getItems() ).containsExactly( "c" );
    }

    @ProcessorTest
    @WithClasses(Issue3342Mapper.class)
    void shouldMapIterableParameterAndItsProperties() {
        Issue3342Mapper mapper = Issue3342Mapper.INSTANCE;

        ItemsWrapper wrapper = mapper.fromCollectionWithoutMapping( Collections.singletonList( "a" ) );
        assertThat( wrapper.getItems() ).containsExactly( "a" );
        assertThat( wrapper.getEmpty() ).isFalse();

        wrapper = mapper.fromSeveralParameters( Collections.singletonList( "a" ), 1 );
        assertThat( wrapper.getItems() ).containsExactly( "a" );
        assertThat( wrapper.getEmpty() ).isFalse();
    }

    @ProcessorTest
    @WithClasses(ErroneousIssue3342Mapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousIssue3342Mapper.class,
                kind = Kind.WARNING,
                line = 20,
                message = "Unmapped target property: \"items\"."
            ),
            @Diagnostic(
                type = ErroneousIssue3342Mapper.class,
                kind = Kind.ERROR,
                line = 20,
                message = "Can't map the iterable source parameter \"other\" to any target property. " +
                    "Consider adding a @Mapping for it."
            ),
            @Diagnostic(
                type = ErroneousIssue3342Mapper.class,
                kind = Kind.ERROR,
                line = 24,
                message = "Can't map the iterable source parameter \"items\" to any target property. " +
                    "Consider adding a @Mapping for it."
            )
        }
    )
    void shouldReportErrorWhenIterableParameterIsNotUsed() {
    }
}
