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
public interface Issue3728MapperDeepPropertyFirst {

    @Mapping(target = "c", source = "attr2.deep.c")
    @Mapping(target = "deep", source = "attr2.deep")
    BeanDtoWithDeep map(BeanWithDeep bean);
}
