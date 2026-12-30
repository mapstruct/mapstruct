/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3424;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementRef;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.control.MappingControl;
import org.mapstruct.factory.Mappers;

@Mapper(uses = XmlResultFactory.class)
public interface ObjectResultMapper {

    ObjectResultMapper INSTANCE = Mappers.getMapper( ObjectResultMapper.class );

    Target map(Source source);

    @Mapping(target = "result", qualifiedByName = "wrap")
    Target mapQualified(Source source);

    @Mapping(target = "result", mappingControl = MappingMethodOnly.class)
    Target mapWithMappingMethod(Source source);

    @Retention(RetentionPolicy.CLASS)
    @MappingControl( MappingControl.Use.MAPPING_METHOD )
    @interface MappingMethodOnly {
    }

    XmlTarget mapReference(Source source);

    TypedXmlTarget mapTyped(Source source);

    @Mapping(target = "result", resultType = XmlResultFactory.ResultElement.class)
    Target mapWithResultType(Source source);

    class TypedXmlTarget {
        private JAXBElement<Object> result;

        public JAXBElement<Object> getResult() {
            return result;
        }

        public void setResult(JAXBElement<Object> result) {
            this.result = result;
        }
    }

    class XmlTarget extends Target {
        @XmlElementRef(name = "result")
        private Object result;

        @Override
        public Object getResult() {
            return result;
        }

        @Override
        public void setResult(Object result) {
            this.result = result;
        }
    }

    class Source {
        private Object result;

        public Object getResult() {
            return result;
        }

        public void setResult(Object result) {
            this.result = result;
        }
    }

    class Target {
        private Object result;

        public Object getResult() {
            return result;
        }

        public void setResult(Object result) {
            this.result = result;
        }
    }
}
