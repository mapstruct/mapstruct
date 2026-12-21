/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.jspecify;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface NullMarkedCollectionContainerMapper {

    NullMarkedCollectionContainerMapper INSTANCE = Mappers.getMapper( NullMarkedCollectionContainerMapper.class );

    NullMarkedCollectionContainer copy(NullMarkedCollectionContainer source);

    NullMarkedCollectionContainer patch(
        NullMarkedCollectionContainer form,
        @MappingTarget NullMarkedCollectionContainer target
    );
}
