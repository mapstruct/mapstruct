/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3157;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("3157")
@WithClasses({
    Book.class,
    BookDto.class,
    BookScalars.class,
    BookPrice.class
})
class Issue3157Test {

    @ProcessorTest
    @WithClasses(Issue3157Mapper.class)
    void mappingOnMethodShouldOverrideMappingFromComposition() {
        BookDto dto = new BookDto( 1L, "name", "title", 12.5 );

        Book book = Issue3157Mapper.INSTANCE.withoutPrice( dto );
        assertThat( book.getId() ).isEqualTo( 1L );
        assertThat( book.getName() ).isEqualTo( "name" );
        assertThat( book.getPrice() ).isNull();

        book = Issue3157Mapper.INSTANCE.withTitleAsName( dto );
        assertThat( book.getId() ).isEqualTo( 1L );
        assertThat( book.getName() ).isEqualTo( "title" );
        assertThat( book.getPrice() ).isEqualTo( 12.5 );

        book = Issue3157Mapper.INSTANCE.withTitleAsNameAndFixedPrice( dto );
        assertThat( book.getId() ).isEqualTo( 1L );
        assertThat( book.getName() ).isEqualTo( "title" );
        assertThat( book.getPrice() ).isEqualTo( 9.99 );
    }

    @ProcessorTest
    @WithClasses(ErroneousIssue3157Mapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousIssue3157Mapper.class,
                kind = Kind.ERROR,
                line = 17,
                message = "Target property \"price\" must not be mapped more than once."
            )
        }
    )
    void mappingsFromTwoCompositionsForTheSameTargetShouldStillBeReported() {
    }
}
