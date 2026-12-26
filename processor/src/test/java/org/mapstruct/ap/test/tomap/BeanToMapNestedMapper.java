/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapNestedMapper {

    BeanToMapNestedMapper INSTANCE = Mappers.getMapper( BeanToMapNestedMapper.class );

    Map<String, Object> toMap(Customer customer);

    Map<String, Object> toMap(Customer.Address address);
}
