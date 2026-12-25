/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapConversionMapper {

    BeanToMapConversionMapper INSTANCE = Mappers.getMapper( BeanToMapConversionMapper.class );

    @Mapping(target = "birthday", dateFormat = "dd.MM.yyyy")
    Map<String, String> toStringMap(Customer customer);

    NamedMap<String, Object> toNamedMap(Customer customer);

    @BeanMapping(resultType = HashMap.class)
    void updateNamedMap(Customer customer, @MappingTarget NamedMap<String, Object> map);

    default String join(List<String> values) {
        return values == null ? null : String.join( ",", values );
    }

    default String toString(Customer.Address address) {
        return address.getStreet() + " " + address.getCity();
    }

    class NamedMap<K, V> extends HashMap<K, V> {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
