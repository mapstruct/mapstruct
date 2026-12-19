/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DefaultFruitMapper {

    DefaultFruitMapper INSTANCE = Mappers.getMapper( DefaultFruitMapper.class );

    FruitDefinition fromFruit(Fruit fruit);
}
