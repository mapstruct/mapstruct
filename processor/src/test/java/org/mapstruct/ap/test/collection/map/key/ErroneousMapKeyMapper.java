/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.Map;

import org.mapstruct.MapKeyMapping;
import org.mapstruct.Mapper;

@Mapper
public interface ErroneousMapKeyMapper {

    @MapKeyMapping(source = "not-a-long", target = "first")
    Map<String, String> invalid(Map<Long, String> source);

    @MapKeyMapping(source = "1L", target = "a")
    @MapKeyMapping(source = "1", target = "b")
    Map<String, String> duplicate(Map<Long, String> source);
}
