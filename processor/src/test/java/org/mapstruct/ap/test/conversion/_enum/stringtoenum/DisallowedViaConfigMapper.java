/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import org.mapstruct.Mapper;

@Mapper(config = DisallowedStringToEnumConfig.class)
public interface DisallowedViaConfigMapper {

    FruitDefinition fromFruit(Fruit fruit);
}
