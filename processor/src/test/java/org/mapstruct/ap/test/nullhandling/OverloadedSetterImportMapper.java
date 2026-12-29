/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.time.LocalDate;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * The {@code LocalDate} in the default expression is only imported because of the strategy.
 */
@Mapper
interface OverloadedSetterImportMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    @Mapping(target = "value", source = "value", defaultExpression = "java( LocalDate.now() )")
    void update(Source source, @MappingTarget Target target);

    class Source {

        private LocalDate value;

        public LocalDate getValue() {
            return value;
        }

        public void setValue(LocalDate value) {
            this.value = value;
        }
    }

    class Target {

        private LocalDate value;

        public LocalDate getValue() {
            return value;
        }

        public void setValue(LocalDate value) {
            this.value = value;
        }

        public void setValue(String value) {
            this.value = LocalDate.parse( value );
        }
    }
}
