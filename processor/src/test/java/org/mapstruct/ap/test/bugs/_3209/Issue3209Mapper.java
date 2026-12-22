/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3209;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue3209Mapper {

    Issue3209Mapper INSTANCE = Mappers.getMapper( Issue3209Mapper.class );

    ParentDto map(Parent bean);

    ChildDto map(Child bean);

    @Condition
    static boolean isAvailable(Bean bean) {
        return bean != null && bean.isAvailable();
    }

    abstract class Bean {
        private final boolean available;

        protected Bean(boolean available) {
            this.available = available;
        }

        public boolean isAvailable() {
            return available;
        }
    }

    class Parent extends Bean {
        private final String name;
        private final Child child;

        public Parent(boolean available, String name, Child child) {
            super( available );
            this.name = name;
            this.child = child;
        }

        public String getName() {
            return name;
        }

        public Child getChild() {
            return child;
        }
    }

    class Child extends Bean {
        private final String value;

        public Child(boolean available, String value) {
            super( available );
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    class ParentDto {
        private String name;
        private ChildDto child;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ChildDto getChild() {
            return child;
        }

        public void setChild(ChildDto child) {
            this.child = child;
        }
    }

    class ChildDto {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}
