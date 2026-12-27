/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3320;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue3320Mapper {

    Issue3320Mapper INSTANCE = Mappers.getMapper( Issue3320Mapper.class );

    @Mapping(target = "data", source = "b.c")
    @Mapping(target = "data.kind", constant = "TargetKind")
    Target map(PojoA source);

    @Mapping(target = "data", source = "b.c")
    @Mapping(target = "data.kind", expression = "java(\"TargetKind\")")
    Target mapWithExpression(PojoA source);

    @Mapping(target = "data", source = "b.c")
    @Mapping(target = "data.kind", ignore = true)
    Target mapWithIgnore(PojoA source);

    class PojoA {
        private String type;
        private PojoB b;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public PojoB getB() {
            return b;
        }

        public void setB(PojoB b) {
            this.b = b;
        }
    }

    class PojoB {
        private String type;
        private PojoC c;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public PojoC getC() {
            return c;
        }

        public void setC(PojoC c) {
            this.c = c;
        }
    }

    class PojoC {
        private String type;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    class Target {
        private EventData data;

        public EventData getData() {
            return data;
        }

        public void setData(EventData data) {
            this.data = data;
        }
    }

    class EventData {
        private String type;
        private String kind;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getKind() {
            return kind;
        }

        public void setKind(String kind) {
            this.kind = kind;
        }
    }
}
