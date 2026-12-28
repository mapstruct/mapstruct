/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.conversion;

import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link GetDateTimeFormatterField}.
 */
public class GetDateTimeFormatterFieldTest {

    @Test
    public void shouldProduceValidJavaIdentifierWhenHashCodeIsMinValue() {
        String pattern = "yyyy-MM-dd 'kxixoid'";
        assertThat( pattern.hashCode() ).isEqualTo( Integer.MIN_VALUE );
        assertThat( DateTimeFormatter.ofPattern( pattern ) ).isNotNull();

        String fieldName = GetDateTimeFormatterField.getDateTimeFormatterFieldName( pattern );
        assertThat( fieldName ).isEqualTo( "dateTimeFormatter_yyyy_MM_dd__kxixoid__02147483648" );
        assertThat( fieldName ).doesNotContain( "-" );
    }

}
