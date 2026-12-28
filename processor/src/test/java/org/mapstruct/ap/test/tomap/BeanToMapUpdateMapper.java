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
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapUpdateMapper {

    BeanToMapUpdateMapper INSTANCE = Mappers.getMapper( BeanToMapUpdateMapper.class );

    void update(Customer.Address address, @MappingTarget Map<String, Object> map);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateIgnoringNull(Customer.Address address, @MappingTarget Map<String, Object> map);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "labels", source = "tags")
    void updateLabels(Customer customer, @MappingTarget Map<String, List<String>> map);
}
