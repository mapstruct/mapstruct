/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.util.Map;

import org.mapstruct.Mapper;

/**
 * @author Chinmay Jha
 */
@Mapper
public interface ErroneousStringToMapMapper {

    Map<String, Object> toMap(String source);
}
