/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3993;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(uses = ConditionMapper.class)
public interface EntityMapper {

    Entity map(Model model);

    void update(Model model, @MappingTarget Entity entity, @Context PropertyChangedTracker tracker);
}
