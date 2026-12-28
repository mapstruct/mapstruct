/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface ErroneousBeanToMapNestedTargetMapper {

    @Mapping(target = "address.town", source = "address.city")
    Map<String, Object> toMap(Customer customer);
}
