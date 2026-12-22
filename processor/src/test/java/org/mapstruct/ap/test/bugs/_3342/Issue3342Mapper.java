/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3342;

import java.util.Collection;
import java.util.stream.Stream;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @author Filip Hrisafov
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface Issue3342Mapper {

    Issue3342Mapper INSTANCE = Mappers.getMapper( Issue3342Mapper.class );

    @Mapping(target = "items", source = "items")
    ItemsWrapper fromCollection(Collection<String> items);

    @Mapping(target = "items")
    ItemsWrapper fromCollectionWithImplicitSource(Collection<String> items);

    @Mapping(target = "items", source = "items")
    ItemsWrapper fromStream(Stream<String> items);

    @InheritConfiguration(name = "fromCollection")
    void update(@MappingTarget ItemsWrapper wrapper, Collection<String> items);

    ItemsWrapper fromCollectionWithoutMapping(Collection<String> items);

    ItemsWrapper fromSeveralParameters(Collection<String> items, int other);
}
