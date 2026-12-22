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
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ObjectFactory;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue2436Mapper {

    Issue2436Mapper INSTANCE = Mappers.getMapper( Issue2436Mapper.class );

    @Mapping(target = "property1", source = "source1.property1", defaultValue = "default1")
    @Mapping(target = "property2", source = "source2.property2", defaultExpression = "java(\"default2\")")
    @Mapping(target = "property3", source = "source1.property1")
    Target map(Source1 source1, Source2 source2);

    @Mapping(target = "property2", source = "source2", defaultValue = "default2")
    @Mapping(target = "property3", source = "source2.property2")
    Target mapParameter(Source1 source1, Source2 source2);

    @Mapping(target = "property1", source = "details", defaultValue = "default1")
    @Mapping(target = "property2", source = "details.property2")
    ConstructorTarget mapConstructorParameter(Source1 source1, Source2 details);

    default String asString(Source2 source2) {
        return "mapped-" + source2.getProperty2();
    }

    @BeanMapping(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    @Mapping(target = "nested.property1", source = "source1.property1", defaultValue = "default1")
    NestedBean mapNested(Source1 source1, Source2 source2);

    @Mapping(target = "nested.property1", source = "source1.property1", defaultValue = "default1")
    void updateNested(Source1 source1, Source2 source2, @MappingTarget NestedBean target);

    @Mapping(target = "nested.property1", source = "source1.nested.property1", defaultValue = "default1")
    NestedBean mapNestedPath(NestedBean source1, Source2 source2);

    @Mapping(target = "nested.property1", source = "source1.nested.property1", defaultValue = "default1")
    void updateNestedPath(NestedBean source1, Source2 source2, @MappingTarget NestedBean target);

    @Mapping(target = "nested.property1", source = "source1.nested.property1", defaultValue = "default1")
    NestedBean mapWithPresenceCheck(CheckedSource source1, Source2 source2);

    @Mapping(target = "nested.property1", source = "source1.nested.property1", defaultValue = "default1")
    void updateWithPresenceCheck(CheckedSource source1, Source2 source2, @MappingTarget NestedBean target);

    @ObjectFactory
    default Source1 createNested(Source1 source) {
        return new Source1();
    }

    @ObjectFactory
    default Source1 createNested(Integer source) {
        throw new AssertionError( "Unexpected factory overload" );
    }

    class CheckedSource extends NestedBean {
        public boolean hasNested() {
            return true;
        }
    }

    class NestedBean {
        private Source1 nested;

        public Source1 getNested() {
            return nested;
        }

        public void setNested(Source1 nested) {
            this.nested = nested;
        }
    }
}
