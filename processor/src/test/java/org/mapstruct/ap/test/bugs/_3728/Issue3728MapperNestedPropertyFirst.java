/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3728;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedSourcePolicy = ReportingPolicy.ERROR)
public interface Issue3728MapperNestedPropertyFirst {

    @Mapping(target = "attr21", source = "attr2.attr21")
    @Mapping(target = "nested", source = "attr2")
    BeanDtoWithNested map(Bean bean);
}
