/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapMultipleSourcesMapper {

    BeanToMapMultipleSourcesMapper INSTANCE = Mappers.getMapper( BeanToMapMultipleSourcesMapper.class );

    @Mapping(target = "billingCity", source = "billing.city")
    @Mapping(target = "billingStreet", source = "billing.street")
    Map<String, Object> toMap(Customer.Address billing, Customer.Address shipping, String note);

    @BeanMapping(ignoreUnmappedSourceProperties = "city")
    Map<String, Object> toMapWithCityOfParameter(Customer.Address address, String city);
}
