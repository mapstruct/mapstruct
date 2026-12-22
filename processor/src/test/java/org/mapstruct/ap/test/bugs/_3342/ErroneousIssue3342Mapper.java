/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3342;

import java.util.Collection;
import java.util.stream.Stream;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author Filip Hrisafov
 */
@Mapper
public interface ErroneousIssue3342Mapper {

    ItemsWrapper withoutMatchingProperty(Collection<String> other);

    @Mapping(target = "items", ignore = true)
    @Mapping(target = "empty", constant = "true")
    ItemsWrapper withUnrelatedMappings(Stream<String> items);
}
