/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import org.mapstruct.MapperConfig;
import org.mapstruct.StringToEnumMappingStrategy;

@MapperConfig(stringToEnumMappingStrategy = StringToEnumMappingStrategy.DISALLOW_MAPPING)
public interface DisallowedStringToEnumConfig {
}
