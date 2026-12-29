/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.spi;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CaseEnumTransformationStrategy}.
 */
public class CaseEnumTransformationStrategyTest {

    private final CaseEnumTransformationStrategy strategy = new CaseEnumTransformationStrategy();

    @Test
    public void shouldCapitalizeWithLeadingConsecutiveAndTrailingUnderscores() {
        assertThat( strategy.transform( "_FOO", "capital" ) ).isEqualTo( "_Foo" );
        assertThat( strategy.transform( "FOO__BAR", "capital" ) ).isEqualTo( "Foo__Bar" );
        assertThat( strategy.transform( "DEFAULT_", "capital" ) ).isEqualTo( "Default_" );
        assertThat( strategy.transform( "___", "capital" ) ).isEqualTo( "___" );
        assertThat( strategy.transform( "_FOO__BAR_", "capital" ) ).isEqualTo( "_Foo__Bar_" );
    }

}
