/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3157;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue3157Mapper {

    Issue3157Mapper INSTANCE = Mappers.getMapper( Issue3157Mapper.class );

    @BeanMapping(ignoreByDefault = true)
    @BookScalars
    @Mapping(target = "price", ignore = true)
    Book withoutPrice(BookDto dto);

    @Mapping(target = "name", source = "title")
    @BeanMapping(ignoreByDefault = true)
    @BookScalars
    Book withTitleAsName(BookDto dto);

    @BeanMapping(ignoreByDefault = true)
    @BookScalars
    @Mapping(target = "name", source = "title")
    @Mapping(target = "price", constant = "9.99")
    Book withTitleAsNameAndFixedPrice(BookDto dto);
}
