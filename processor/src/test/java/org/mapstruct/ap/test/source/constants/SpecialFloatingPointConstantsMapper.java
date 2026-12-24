/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.source.constants;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * @author Guman Pratap Singh
 */
@Mapper
public interface SpecialFloatingPointConstantsMapper {

    SpecialFloatingPointConstantsMapper INSTANCE = Mappers.getMapper( SpecialFloatingPointConstantsMapper.class );

    @Mapping(target = "doubleValue", constant = "NaN")
    @Mapping(target = "doubleBoxed", constant = "NaN")
    @Mapping(target = "floatValue", constant = "NaN")
    @Mapping(target = "floatBoxed", constant = "NaN")
    FloatingPointValues mapNaN(String dummy);

    @Mapping(target = "doubleValue", constant = "POSITIVE_INFINITY")
    @Mapping(target = "doubleBoxed", constant = "NEGATIVE_INFINITY")
    @Mapping(target = "floatValue", constant = "POSITIVE_INFINITY")
    @Mapping(target = "floatBoxed", constant = "NEGATIVE_INFINITY")
    FloatingPointValues mapInfinity(String dummy);

    @Mapping(target = "doubleValue", constant = "MAX_VALUE")
    @Mapping(target = "doubleBoxed", constant = "MIN_VALUE")
    @Mapping(target = "floatValue", constant = "MAX_VALUE")
    @Mapping(target = "floatBoxed", constant = "MIN_VALUE")
    FloatingPointValues mapLimits(String dummy);

    @Mapping(target = "doubleValue", source = "doubleBoxed", defaultValue = "NaN")
    @Mapping(target = "doubleBoxed", defaultValue = "NEGATIVE_INFINITY")
    @Mapping(target = "floatValue", source = "floatBoxed", defaultValue = "NaN")
    @Mapping(target = "floatBoxed", defaultValue = "MAX_VALUE")
    FloatingPointValues mapDefaults(FloatingPointValues source);

    class FloatingPointValues {

        private double doubleValue;
        private Double doubleBoxed;
        private float floatValue;
        private Float floatBoxed;

        public double getDoubleValue() {
            return doubleValue;
        }

        public void setDoubleValue(double doubleValue) {
            this.doubleValue = doubleValue;
        }

        public Double getDoubleBoxed() {
            return doubleBoxed;
        }

        public void setDoubleBoxed(Double doubleBoxed) {
            this.doubleBoxed = doubleBoxed;
        }

        public float getFloatValue() {
            return floatValue;
        }

        public void setFloatValue(float floatValue) {
            this.floatValue = floatValue;
        }

        public Float getFloatBoxed() {
            return floatBoxed;
        }

        public void setFloatBoxed(Float floatBoxed) {
            this.floatBoxed = floatBoxed;
        }
    }
}
