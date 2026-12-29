/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.optional.nullvaluepropertyignore;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OptionalNullValuePropertyIgnoreMapper {

    OptionalNullValuePropertyIgnoreMapper INSTANCE = Mappers.getMapper(
        OptionalNullValuePropertyIgnoreMapper.class );

    Target map(Source source);

    void update(Source source, @MappingTarget Target target);
}
