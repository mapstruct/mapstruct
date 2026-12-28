/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.List;
import java.util.Map;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapNullValueMapper {

    BeanToMapNullValueMapper INSTANCE = Mappers.getMapper( BeanToMapNullValueMapper.class );

    @Mapping(target = "address", ignore = true)
    Map<String, String> setToNull(Customer customer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "address", ignore = true)
    Map<String, String> ignore(Customer customer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "name", defaultValue = "unknown")
    Map<String, String> setToDefault(Customer customer);

    default String join(List<String> values) {
        return values == null ? null : String.join( ",", values );
    }
}
