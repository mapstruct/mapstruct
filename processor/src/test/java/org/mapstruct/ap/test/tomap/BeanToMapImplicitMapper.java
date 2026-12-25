/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper(unmappedSourcePolicy = ReportingPolicy.ERROR, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface BeanToMapImplicitMapper {

    BeanToMapImplicitMapper INSTANCE = Mappers.getMapper( BeanToMapImplicitMapper.class );

    Map<String, Object> toMap(Customer customer);

    SortedMap<String, Object> toSortedMap(Customer customer);

    Optional<Map<String, Object>> toOptionalMap(Optional<Customer> customer);
}
