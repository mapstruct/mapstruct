/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.List;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.SourcePropertyName;
import org.mapstruct.TargetPropertyName;

/**
 * Pins that a condition method gets the property names, no matter how the property is assigned.
 */
@Mapper
interface ConditionNullHandlingMapper {

    @Mapping(target = "value", source = "sourceValue")
    @Mapping(target = "bean", source = "sourceBean")
    @Mapping(target = "values", source = "sourceValues")
    void update(Source source, @MappingTarget Target target);

    void updateBean(Bean source, @MappingTarget Bean target);

    @Condition
    default boolean check(Object value, @TargetPropertyName String targetName, @SourcePropertyName String sourceName) {
        return value != null && !targetName.equals( sourceName );
    }

    class Bean {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    class Source {

        private String sourceValue;

        private Bean sourceBean;

        private List<String> sourceValues;

        public String getSourceValue() {
            return sourceValue;
        }

        public void setSourceValue(String sourceValue) {
            this.sourceValue = sourceValue;
        }

        public Bean getSourceBean() {
            return sourceBean;
        }

        public void setSourceBean(Bean sourceBean) {
            this.sourceBean = sourceBean;
        }

        public List<String> getSourceValues() {
            return sourceValues;
        }

        public void setSourceValues(List<String> sourceValues) {
            this.sourceValues = sourceValues;
        }
    }

    class Target {

        private String value;

        private Bean bean;

        private List<String> values;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public Bean getBean() {
            return bean;
        }

        public void setBean(Bean bean) {
            this.bean = bean;
        }

        public List<String> getValues() {
            return values;
        }

        public void setValues(List<String> values) {
            this.values = values;
        }
    }
}
