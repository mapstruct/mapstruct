/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3822;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface Issue3822Mapper {

    @Mapping(target = "inner.name", source = "name")
    Output map(Input input);

    record Input(String name) {
    }

    record Output(Inner inner) {
    }

    record Inner(String name, String anotherOne) {
    }
}
