/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._2436;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue2436UpdateMapper {

    Issue2436UpdateMapper INSTANCE = Mappers.getMapper( Issue2436UpdateMapper.class );

    @Mapping(target = "property1", source = "source1.property1", defaultValue = "default1")
    @Mapping(target = "property2", source = "source2.property2")
    @Mapping(target = "property3", ignore = true)
    void update(Source1 source1, Source2 source2, @MappingTarget Target target);

    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    @Mapping(target = "property1", source = "property1", defaultExpression = "java(\"default1\")")
    @Mapping(target = "property2", ignore = true)
    @Mapping(target = "property3", ignore = true)
    void update(Source1 source1, @MappingTarget Target target);

    @Mapping(target = "property1", source = "value", defaultValue = "default1")
    @Mapping(target = "property2", source = "value")
    @Mapping(target = "property3", ignore = true)
    void updateParameter(String value, @MappingTarget Target target);

    @Mapping(target = "child", source = "source.property1", defaultExpression = "java(new Target())")
    @Mapping(target = "name", source = "source.property1", defaultValue = "default")
    void updateChildProperty(Source1 source, Source2 other, @MappingTarget TargetWithChild target);

    @Mapping(target = "child", source = "source", defaultExpression = "java(new Target())")
    @Mapping(target = "name", ignore = true)
    void updateChildParameter(Source1 source, @MappingTarget TargetWithChild target);

    class TargetWithChild {
        private Target child;
        private String name;

        public Target getChild() {
            return child;
        }

        public void setChild(Target child) {
            this.child = child;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
