/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3055;

import org.mapstruct.Mapper;
import org.mapstruct.SubclassMapping;
import org.mapstruct.factory.Mappers;

/**
 * @author Guman Pratap Singh
 */
@Mapper
public interface Issue3055Mapper {

    Issue3055Mapper INSTANCE = Mappers.getMapper( Issue3055Mapper.class );

    @SubclassMapping(source = SubSource.class, target = SubTarget.class)
    @SubclassMapping(source = Source.class, target = FallbackTarget.class)
    Target map(Source source);

    class Source {
        private final String value;

        public Source(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    class SubSource extends Source {
        public SubSource(String value) {
            super( value );
        }
    }

    class OtherSubSource extends Source {
        public OtherSubSource(String value) {
            super( value );
        }
    }

    abstract class Target {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    class SubTarget extends Target {
    }

    class FallbackTarget extends Target {
    }
}
