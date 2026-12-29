/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;

/**
 * Pins the generated null handling for adders.
 */
// the generated code does not import Stream on its own
@Mapper(collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED, imports = Stream.class)
interface AdderNullHandlingMapper {

    AdderTarget fromStream(StreamSource source);

    class StreamSource {

        private Stream<String> values;

        public Stream<String> getValues() {
            return values;
        }

        public void setValues(Stream<String> values) {
            this.values = values;
        }
    }

    class AdderTarget {

        private List<String> values;

        public List<String> getValues() {
            return values;
        }

        public void setValues(List<String> values) {
            this.values = values;
        }

        public void addValue(String value) {
            if ( values == null ) {
                values = new ArrayList<>();
            }
            values.add( value );
        }
    }
}
