/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.Map;

import org.mapstruct.MapKeyMapping;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TypedMapKeyMapper {

    TypedMapKeyMapper INSTANCE = Mappers.getMapper( TypedMapKeyMapper.class );

    enum Key {
        FIRST, SECOND
    }

    @MapKeyMapping(source = "FIRST", target = "SECOND")
    Map<Key, String> enums(Map<Key, String> source);

    @MapKeyMapping(source = "1", target = "10")
    Map<Short, String> numbers(Map<Byte, String> source);

    @MapKeyMapping(source = "1.5", target = "2.5")
    Map<Double, String> decimals(Map<Float, String> source);

    @MapKeyMapping(source = "'", target = "\n")
    Map<Character, String> characters(Map<Character, String> source);

    @MapKeyMapping(source = "true", target = "false")
    Map<Boolean, String> booleans(Map<Boolean, String> source);
}
