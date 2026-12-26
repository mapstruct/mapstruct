/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;
import java.util.TreeMap;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapDefinedMapper {

    BeanToMapDefinedMapper INSTANCE = Mappers.getMapper( BeanToMapDefinedMapper.class );

    @Mapping(target = "fullName", source = "customer.name")
    @Mapping(target = "address\\.city", source = "address.city")
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "type", constant = "person")
    @Mapping(target = "adult", expression = "java( customer.getAge() >= 18 )")
    Map<String, Object> toMap(Customer customer);

    @BeanMapping(ignoreUnmappedSourceProperties = { "tags", "birthday" })
    @Mapping(target = ".", source = "address")
    Map<String, Object> toFlatMap(Customer customer);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "full name", source = "name")
    Map<String, Object> toNameMap(Customer customer);

    @BeanMapping(resultType = TreeMap.class)
    @Mapping(target = "years", source = "age")
    @Mapping(target = "age", ignore = true)
    Map<String, Object> toSortedMap(Customer customer);
}
