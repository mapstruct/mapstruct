/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.Optional;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Pins the generated null handling for properties that are not collections, maps or adders.
 */
@Mapper
interface PlainNullHandlingMapper {

    // 4141: shows the current and not the desired behaviour, the check should use Optional#isPresent
    void updateFromOptional(OptionalSource source, @MappingTarget BeanTarget target);

    // 4184: shows the current and not the desired behaviour, the condition is ignored
    @Mapping(target = "bean", source = ".", conditionExpression = "java( source.isActive() )")
    void updateFromParameter(ParameterSource source, @MappingTarget BeanTarget target);

    void updateBeanFromParameter(ParameterSource source, @MappingTarget Bean target);

    // shows the current and not the desired behaviour, the default expression is ignored
    @Mapping(target = "bean", source = "bean", defaultExpression = "java( new Bean() )")
    void updateWithDefault(BeanSource source, @MappingTarget BeanTarget target);

    void updateBean(Bean source, @MappingTarget Bean target);

    // whitespace in the condition is collapsed, unlike for properties that are not updated
    @Mapping(target = "bean", source = "bean",
        conditionExpression = "java( !\"a  b\"\n    .equals( source.getBean().getName() ) )")
    void updateWithMultilineCondition(BeanSource source, @MappingTarget BeanTarget target);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    @Mapping(target = "value", source = "value", defaultValue = "x")
    void defaultWins(ValueSource source, @MappingTarget ValueTarget target);

    @Mapping(target = "value", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    void primitiveTarget(IntegerSource source, @MappingTarget PrimitiveTarget target);

    class Bean {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    class OptionalBean {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    class OptionalSource {

        private Optional<OptionalBean> bean;

        public Optional<OptionalBean> getBean() {
            return bean;
        }

        public void setBean(Optional<OptionalBean> bean) {
            this.bean = bean;
        }
    }

    class ParameterSource {

        private String name;

        private boolean active;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    class BeanSource {

        private Bean bean;

        public Bean getBean() {
            return bean;
        }

        public void setBean(Bean bean) {
            this.bean = bean;
        }
    }

    class BeanTarget {

        private Bean bean;

        public Bean getBean() {
            return bean;
        }

        public void setBean(Bean bean) {
            this.bean = bean;
        }
    }

    class ValueSource {

        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    class ValueTarget {

        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    class IntegerSource {

        private Integer value;

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }
    }

    class PrimitiveTarget {

        private int value;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }
}
