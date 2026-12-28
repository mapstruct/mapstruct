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
public interface EnumToStringAllowedMapper {

    EnumToStringAllowedMapper INSTANCE = Mappers.getMapper( EnumToStringAllowedMapper.class );

    Fruit toFruit(FruitDefinition definition);
}
