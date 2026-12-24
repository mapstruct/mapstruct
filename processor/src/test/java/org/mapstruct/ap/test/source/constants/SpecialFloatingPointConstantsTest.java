/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.source.constants;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.test.source.constants.SpecialFloatingPointConstantsMapper.FloatingPointValues;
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
@IssueKey("1471")
@WithClasses(SpecialFloatingPointConstantsMapper.class)
public class SpecialFloatingPointConstantsTest {

    @ProcessorTest
    public void shouldMapNaN() {
        FloatingPointValues target = SpecialFloatingPointConstantsMapper.INSTANCE.mapNaN( "dummy" );

        assertThat( target.getDoubleValue() ).isNaN();
        assertThat( target.getDoubleBoxed() ).isNaN();
        assertThat( target.getFloatValue() ).isNaN();
        assertThat( target.getFloatBoxed() ).isNaN();
    }

    @ProcessorTest
    public void shouldMapInfinity() {
        FloatingPointValues target = SpecialFloatingPointConstantsMapper.INSTANCE.mapInfinity( "dummy" );

        assertThat( target.getDoubleValue() ).isEqualTo( Double.POSITIVE_INFINITY );
        assertThat( target.getDoubleBoxed() ).isEqualTo( Double.NEGATIVE_INFINITY );
        assertThat( target.getFloatValue() ).isEqualTo( Float.POSITIVE_INFINITY );
        assertThat( target.getFloatBoxed() ).isEqualTo( Float.NEGATIVE_INFINITY );
    }

    @ProcessorTest
    public void shouldMapLimits() {
        FloatingPointValues target = SpecialFloatingPointConstantsMapper.INSTANCE.mapLimits( "dummy" );

        assertThat( target.getDoubleValue() ).isEqualTo( Double.MAX_VALUE );
        assertThat( target.getDoubleBoxed() ).isEqualTo( Double.MIN_VALUE );
        assertThat( target.getFloatValue() ).isEqualTo( Float.MAX_VALUE );
        assertThat( target.getFloatBoxed() ).isEqualTo( Float.MIN_VALUE );
    }

    @ProcessorTest
    public void shouldUseSpecialValuesAsDefaultValues() {
        FloatingPointValues target =
            SpecialFloatingPointConstantsMapper.INSTANCE.mapDefaults( new FloatingPointValues() );

        assertThat( target.getDoubleValue() ).isNaN();
        assertThat( target.getDoubleBoxed() ).isEqualTo( Double.NEGATIVE_INFINITY );
        assertThat( target.getFloatValue() ).isNaN();
        assertThat( target.getFloatBoxed() ).isEqualTo( Float.MAX_VALUE );
    }

    @ProcessorTest
    @WithClasses(ErroneousSpecialFloatingPointConstantsMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(type = ErroneousSpecialFloatingPointConstantsMapper.class,
                kind = Kind.ERROR,
                line = 20,
                alternativeLine = 22, // javac reports the error on the method instead of the annotation
                message = "Can't map \"-NaN\" to \"double doubleValue\". " +
                    "Reason: NaN is only allowed without a sign or suffix."),
            @Diagnostic(type = ErroneousSpecialFloatingPointConstantsMapper.class,
                kind = Kind.ERROR,
                line = 21,
                alternativeLine = 22, // javac reports the error on the method instead of the annotation
                message = "Can't map \"NaNf\" to \"float floatValue\". " +
                    "Reason: NaN is only allowed without a sign or suffix.")
        }
    )
    public void shouldReportNaNWithSignOrSuffix() {
    }
}
