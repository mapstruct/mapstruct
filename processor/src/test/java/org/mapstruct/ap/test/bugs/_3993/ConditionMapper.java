/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3993;

import org.mapstruct.Condition;
import org.mapstruct.Context;
import org.mapstruct.Mapper;

@Mapper
public interface ConditionMapper {

    @Condition
    default boolean isPresent(String value) {
        return value != null && !value.isEmpty();
    }

    @Condition
    default boolean isPresent(String value, @Context PropertyChangedTracker tracker) {
        boolean present = value != null && !value.isEmpty();
        if ( tracker != null && present ) {
            tracker.markChanged();
        }
        return present;
    }
}
