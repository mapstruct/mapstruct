/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4038;

import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(
    collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface Issue4038Mapper {

    Issue4038Mapper INSTANCE = Mappers.getMapper( Issue4038Mapper.class );

    TargetBean mapBean(Source source);

    TargetWithBuilder mapBuilder(Source source);

    TargetWithGetterOnly mapGetterOnly(Source source);
}
