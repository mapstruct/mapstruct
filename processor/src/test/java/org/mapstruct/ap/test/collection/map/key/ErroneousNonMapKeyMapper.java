/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.List;

import org.mapstruct.MapKeyMapping;
import org.mapstruct.Mapper;

@Mapper
public interface ErroneousNonMapKeyMapper {

    @MapKeyMapping(source = "old", target = "new")
    List<String> invalid(List<String> source);
}
