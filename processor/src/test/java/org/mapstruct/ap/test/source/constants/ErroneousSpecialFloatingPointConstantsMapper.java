/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.source.constants;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ap.test.source.constants.SpecialFloatingPointConstantsMapper.FloatingPointValues;

/**
 * @author Guman Pratap Singh
 */
@Mapper
public interface ErroneousSpecialFloatingPointConstantsMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "doubleValue", constant = "-NaN")
    @Mapping(target = "floatValue", constant = "NaNf")
    FloatingPointValues map(String dummy);
}
