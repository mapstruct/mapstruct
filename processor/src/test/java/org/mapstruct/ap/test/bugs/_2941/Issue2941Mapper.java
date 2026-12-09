/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._2941;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue2941Mapper {

    Issue2941Mapper INSTANCE = Mappers.getMapper( Issue2941Mapper.class );

    @Mapping(target = "child.lastName", source = "lastName")
    Parent map(Parent dto, String lastName);

    class Parent {
        //CHECKSTYLE:OFF
        public Child child;
        //CHECKSTYLE:ON
    }

    class Child {
        //CHECKSTYLE:OFF
        public String firstName;
        public String lastName;
        //CHECKSTYLE:ON
    }
}
