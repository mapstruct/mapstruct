/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.Map;

import org.mapstruct.Context;
import org.mapstruct.MapKeyMapping;
import org.mapstruct.MapMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper
public interface MapKeyMapper {

    MapKeyMapper INSTANCE = Mappers.getMapper( MapKeyMapper.class );

    @MapKeyMapping(source = "Cash_Amount", target = "value")
    @MapKeyMapping(source = "Date_Of_Money_Movement", target = "valueDate")
    Map<String, String> rename(Map<String, String> source);

    @MapKeyMapping(source = "42L", target = "headquarters")
    @MapMapping(keyQualifiedByName = "company")
    Map<String, String> rename(Map<Long, String> source, @Context int context);

    @MapKeyMapping(source = "old", target = "new")
    void renameInto(Map<String, String> source, @MappingTarget Map<String, String> target);

    @MapKeyMapping(source = "quoted\"key", target = "line\nbreak")
    Map<String, String> escaped(Map<String, String> source);

    Map<String, String> unchanged(Map<String, String> source);

    @Named("company")
    default String company(Long key) {
        return key == null ? null : "company-" + key;
    }
}
