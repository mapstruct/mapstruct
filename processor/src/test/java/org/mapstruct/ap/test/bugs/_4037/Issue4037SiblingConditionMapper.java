/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4037;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

/**
 * Conditions that legitimately use a sibling source parameter must keep being applied.
 */
@Mapper
public interface Issue4037SiblingConditionMapper {

    Issue4037SiblingConditionMapper INSTANCE = Mappers.getMapper( Issue4037SiblingConditionMapper.class );

    @Mapping(target = "number", conditionQualifiedByName = "numbersAllowed")
    Target map(Source source, Config config);

    @Condition
    default boolean isPresent(String value, Config config) {
        return value != null && config.isNamesAllowed();
    }

    @Condition
    @Named("numbersAllowed")
    default boolean numbersAllowed(Config config) {
        return config.isNumbersAllowed();
    }

    class Source {
        private final String name;
        private final Integer number;

        public Source(String name, Integer number) {
            this.name = name;
            this.number = number;
        }

        public String getName() {
            return name;
        }

        public Integer getNumber() {
            return number;
        }
    }

    class Target {
        private String name;
        private Integer number;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getNumber() {
            return number;
        }

        public void setNumber(Integer number) {
            this.number = number;
        }
    }

    class Config {
        private final boolean namesAllowed;
        private final boolean numbersAllowed;

        public Config(boolean namesAllowed, boolean numbersAllowed) {
            this.namesAllowed = namesAllowed;
            this.numbersAllowed = numbersAllowed;
        }

        public boolean isNamesAllowed() {
            return namesAllowed;
        }

        public boolean isNumbersAllowed() {
            return numbersAllowed;
        }
    }
}
