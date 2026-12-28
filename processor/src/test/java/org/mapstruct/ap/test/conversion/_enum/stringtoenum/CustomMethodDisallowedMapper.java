/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import org.mapstruct.Mapper;
import org.mapstruct.StringToEnumMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper(stringToEnumMappingStrategy = StringToEnumMappingStrategy.DISALLOW_MAPPING)
public interface CustomMethodDisallowedMapper {

    CustomMethodDisallowedMapper INSTANCE = Mappers.getMapper( CustomMethodDisallowedMapper.class );

    FruitDefinition fromFruit(Fruit fruit);

    default FruitType mapFruitType(String value) {
        if ( value == null ) {
            return null;
        }
        try {
            return FruitType.valueOf( value );
        }
        catch ( IllegalArgumentException ex ) {
            return FruitType.UNKNOWN;
        }
    }
}
