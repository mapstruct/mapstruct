/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.frommap;

import java.util.Map;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.SourcePropertyName;
import org.mapstruct.factory.Mappers;

@Mapper
public interface MapToBeanEscapedSourceMapper {

    MapToBeanEscapedSourceMapper INSTANCE = Mappers.getMapper( MapToBeanEscapedSourceMapper.class );

    @Mapping(target = "first", source = "first\\.value")
    // The generated code contains the key as it is written here, so this is the key second\value
    @Mapping(target = "second", source = "second\\\\value")
    Target map(Map<String, String> source);

    @Mapping(target = "first", source = "one.some\\.value")
    @Mapping(target = "second", source = "two.some\\.value")
    Target mapMultiple(Map<String, String> one, Map<String, String> two);

    @Mapping(target = ".", source = "some\\.value")
    Target mapNested(Map<String, Target> source);

    @Condition
    default boolean isAllowed(String value, @SourcePropertyName String sourceName) {
        return value != null && !value.equals( "skip " + sourceName );
    }

    class Target {
        private String first;
        private String second;

        public String getFirst() {
            return first;
        }

        public void setFirst(String first) {
            this.first = first;
        }

        public String getSecond() {
            return second;
        }

        public void setSecond(String second) {
            this.second = second;
        }
    }
}
