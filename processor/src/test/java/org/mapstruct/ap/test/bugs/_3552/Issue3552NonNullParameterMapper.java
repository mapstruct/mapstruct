/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3552;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author Filip Hrisafov
 */
@Mapper
public interface Issue3552NonNullParameterMapper {

    Issue3552NonNullParameterMapper INSTANCE = Mappers.getMapper( Issue3552NonNullParameterMapper.class );

    @BeanMapping(
        ignoreByDefault = true,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL
    )
    @Mapping(target = "sizes")
    Room updateSetToNull(RoomUpdate update, @MappingTarget Room.Builder builder);

    @BeanMapping(
        ignoreByDefault = true,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT
    )
    @Mapping(target = "sizes")
    Room updateSetToDefault(RoomUpdate update, @MappingTarget Room.Builder builder);

    default List<String> mapSizes(@NonNull List<Integer> sizes) {
        List<String> result = new ArrayList<>( sizes.size() );
        for ( Integer size : sizes ) {
            result.add( size + " m2" );
        }
        return result;
    }
}
