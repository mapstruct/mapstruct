/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4180;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue4180Mapper {

    Issue4180Mapper INSTANCE = Mappers.getMapper( Issue4180Mapper.class );

    class Source1 {
    }

    class Source2 {

        public String b;
    }

    class Target {

        public final String a;

        public String b;

        public Target(String a) {
            this.a = a;
        }
    }

    default String asString(Source2 source) {
        return source.b;
    }

    @Mapping(target = "a", source = "source2", defaultValue = "da")
    @Mapping(target = "b", source = "source2.b", defaultValue = "db")
    Target map(Source1 source1, Source2 source2);
}
