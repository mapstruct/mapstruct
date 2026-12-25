/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.value.specialcharacters;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SymbolMapper {

    SymbolMapper INSTANCE = Mappers.getMapper( SymbolMapper.class );

    @ValueMapping(source = "INCH", target = "\"")
    @ValueMapping(source = "NEW_FOLDER", target = "C:\\new")
    @ValueMapping(source = "LINE_BREAK", target = "\n")
    String toString(Symbol symbol);

    @InheritInverseConfiguration
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.NULL)
    Symbol toSymbol(String string);
}
