/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.forged;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface NestedListMapper {
    NestedListMapper INSTANCE = Mappers.getMapper( NestedListMapper.class );

    List<List<Long>> map(List<List<String>> values);

    List<List<List<Integer>>> mapCube(List<List<List<String>>> values);
}
