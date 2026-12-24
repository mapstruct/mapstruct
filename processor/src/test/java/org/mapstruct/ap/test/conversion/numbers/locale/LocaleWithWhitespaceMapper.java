/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion.numbers.locale;

import java.util.List;
import java.util.Map;

import org.mapstruct.IterableMapping;
import org.mapstruct.MapMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface LocaleWithWhitespaceMapper {

    LocaleWithWhitespaceMapper INSTANCE = Mappers.getMapper( LocaleWithWhitespaceMapper.class );

    @Mapping(target = "price", numberFormat = "#,##0.00", locale = " de ")
    Target map(Source source);

    @IterableMapping(numberFormat = "#,##0.00", locale = "de ")
    List<String> map(List<Double> prices);

    @MapMapping(keyNumberFormat = "#,##0.00", valueNumberFormat = "#,##0.00", locale = " de")
    Map<String, String> map(Map<Double, Double> prices);
}
