/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3157;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;

@Mapper
public interface ErroneousIssue3157Mapper {

    @BeanMapping(ignoreByDefault = true)
    @BookScalars
    @BookPrice
    Book map(BookDto dto);
}
