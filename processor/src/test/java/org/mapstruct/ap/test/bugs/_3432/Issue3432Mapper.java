/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3432;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author Filip Hrisafov
 */
@Mapper
public interface Issue3432Mapper {

    Issue3432Mapper INSTANCE = Mappers.getMapper( Issue3432Mapper.class );

    Target map(Source source);

    default String mapToString(Object value) {
        return (String) value;
    }

    default Number mapToNumber(Object value) {
        return (Number) value;
    }

    class Source {

        private final Object value;

        public Source(Object value) {
            this.value = value;
        }

        public Object getValue() {
            return value;
        }
    }

    class Target {

        private int value;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }
}
