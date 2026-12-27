/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.ArrayList;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Pins the generated null handling for collections that are set or updated.
 */
@Mapper
public interface CollectionNullHandlingMapper {

    // the strategy is ignored when there is a presence check
    @Mapping(target = "values", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    void existingWithPresenceSetToDefault(PresenceSource source, @MappingTarget ListTarget target);

    // the strategy is ignored when there is a presence check
    @Mapping(target = "values", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.CLEAR)
    void existingWithPresenceClear(PresenceSource source, @MappingTarget ListTarget target);

    void getterOnlyUpdate(ListSource source, @MappingTarget GetterTarget target);

    NoCopyTarget noCopyConstructor(NoCopySource source);

    class ListSource {

        private List<String> values;

        public List<String> getValues() {
            return values;
        }

        public void setValues(List<String> values) {
            this.values = values;
        }
    }

    class PresenceSource {

        private List<String> values;

        public List<String> getValues() {
            return values;
        }

        public boolean hasValues() {
            return values != null;
        }

        public void setValues(List<String> values) {
            this.values = values;
        }
    }

    class ListTarget {

        private List<String> values;

        public List<String> getValues() {
            return values;
        }

        public void setValues(List<String> values) {
            this.values = values;
        }
    }

    class GetterTarget {

        private final List<String> values = new ArrayList<>();

        public List<String> getValues() {
            return values;
        }
    }

    class NoCopySource {

        private NoCopyList values;

        public NoCopyList getValues() {
            return values;
        }

        public void setValues(NoCopyList values) {
            this.values = values;
        }
    }

    class NoCopyTarget {

        private NoCopyList values;

        public NoCopyList getValues() {
            return values;
        }

        public void setValues(NoCopyList values) {
            this.values = values;
        }
    }

    class NoCopyList extends ArrayList<String> {

        public NoCopyList() {
        }
    }
}
