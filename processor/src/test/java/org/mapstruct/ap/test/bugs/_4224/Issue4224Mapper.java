/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4224;

import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue4224Mapper {

    Issue4224Mapper INSTANCE = Mappers.getMapper( Issue4224Mapper.class );

    @Mapping(target = "code", source = "code")
    ConstructorTarget mapToConstructor(Source source, Optional<String> code);

    @Mapping(target = "code", source = "code")
    BeanTarget mapToBean(Source source, Optional<String> code);

    @Mapping(target = "code", source = "code")
    StringTarget mapToString(Source source, Optional<String> code);

    class Source {
        private final String name;

        public Source(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    class ConstructorTarget {
        private final String name;
        private final Optional<String> code;

        public ConstructorTarget(String name, Optional<String> code) {
            this.name = name;
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public Optional<String> getCode() {
            return code;
        }
    }

    class BeanTarget {
        private String name;
        private Optional<String> code;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Optional<String> getCode() {
            return code;
        }

        public void setCode(Optional<String> code) {
            this.code = code;
        }
    }

    class StringTarget {
        private String name;
        private String code;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }
}
