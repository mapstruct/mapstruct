/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.value.specialcharacters;

import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses( { Symbol.class, SymbolMapper.class } )
public class ValueMappingSpecialCharactersTest {

    @ProcessorTest
    public void shouldEscapeSpecialCharactersInTargetStrings() {
        assertThat( SymbolMapper.INSTANCE.toString( Symbol.INCH ) ).isEqualTo( "\"" );
        assertThat( SymbolMapper.INSTANCE.toString( Symbol.NEW_FOLDER ) ).isEqualTo( "C:\\new" );
        assertThat( SymbolMapper.INSTANCE.toString( Symbol.LINE_BREAK ) ).isEqualTo( "\n" );
    }

    @ProcessorTest
    public void shouldEscapeSpecialCharactersInSourceStrings() {
        assertThat( SymbolMapper.INSTANCE.toSymbol( "\"" ) ).isEqualTo( Symbol.INCH );
        assertThat( SymbolMapper.INSTANCE.toSymbol( "C:\\new" ) ).isEqualTo( Symbol.NEW_FOLDER );
        assertThat( SymbolMapper.INSTANCE.toSymbol( "\n" ) ).isEqualTo( Symbol.LINE_BREAK );
    }
}
