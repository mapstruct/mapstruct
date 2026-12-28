/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.injectionstrategy.spring.constructor;

import org.mapstruct.MapperConfig;

@MapperConfig(config = ConstructorSpringConfig.class, uses = GenderSpringConstructorMapper.class)
public interface ChainedSpringConstructorConfig {
}
