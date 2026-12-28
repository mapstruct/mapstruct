/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4145;

import java.util.ArrayList;
import java.util.List;

import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface Issue4145Mapper {

    @Mapping(target = "list", expression = "java(java.util.Arrays.asList( \"test2\" ))")
    Target mapExpression(Source source);

    @Mapping(target = "list", constant = "testConstant")
    Target mapConstant(Source source);

    class Source {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    class Target {
        private final List<String> list = new ArrayList<>();

        public List<String> getList() {
            return list;
        }

        public void addList(String item) {
            list.add( item );
        }
    }
}
