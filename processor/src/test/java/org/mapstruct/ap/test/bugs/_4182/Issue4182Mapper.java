/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4182;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue4182Mapper {

    Issue4182Mapper INSTANCE = Mappers.getMapper( Issue4182Mapper.class );

    void copy(Value source, @MappingTarget Value target);
}
