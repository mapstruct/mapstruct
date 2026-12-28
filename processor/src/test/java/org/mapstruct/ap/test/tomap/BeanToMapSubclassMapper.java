/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.AbstractMap;
import java.util.HashMap;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.SubclassMapping;
import org.mapstruct.factory.Mappers;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface BeanToMapSubclassMapper {

    BeanToMapSubclassMapper INSTANCE = Mappers.getMapper( BeanToMapSubclassMapper.class );

    @SubclassMapping(source = Company.class, target = CompanyMap.class)
    @BeanMapping(resultType = HashMap.class)
    AbstractMap<String, Object> toMap(Contact contact);

    class Contact {

        private final String name;

        public Contact(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    class Company extends Contact {

        public Company(String name) {
            super( name );
        }
    }

    class CompanyMap extends HashMap<String, Object> {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
