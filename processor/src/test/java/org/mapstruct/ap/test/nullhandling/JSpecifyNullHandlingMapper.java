/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import org.jspecify.annotations.NonNull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Pins the generated null handling for sources that are never {@code null} according to JSpecify.
 */
@Mapper
interface JSpecifyNullHandlingMapper {

    // unlike SET_TO_DEFAULT, there is no else for SET_TO_NULL
    @Mapping(target = "value", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    void presenceSetToNull(Source source, @MappingTarget Target target);

    @Mapping(target = "value", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    void presenceSetToDefault(Source source, @MappingTarget Target target);

    class Source {

        private String value;

        public @NonNull String getValue() {
            return value;
        }

        public boolean hasValue() {
            return value != null;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    class Target {

        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}
