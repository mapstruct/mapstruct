/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;
import java.util.TreeMap;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ObjectFactory;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapWithFactoryMapper {

    BeanToMapWithFactoryMapper INSTANCE = Mappers.getMapper( BeanToMapWithFactoryMapper.class );

    Map<String, Object> toMap(Customer.Address address);

    @ObjectFactory
    default Map<String, Object> createMap() {
        return new TreeMap<>( String.CASE_INSENSITIVE_ORDER );
    }

    @AfterMapping
    default void addLabel(Customer.Address address, @MappingTarget Map<String, Object> map) {
        map.put( "label", address.getStreet() + ", " + map.get( "CITY" ) );
    }
}
