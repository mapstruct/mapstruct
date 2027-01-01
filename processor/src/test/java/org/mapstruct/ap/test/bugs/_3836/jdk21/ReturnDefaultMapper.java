/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3836.jdk21;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.SubclassMapping;

@Mapper(
    nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ReturnDefaultMapper {

    @Mapping(source = "a", target = "to")
    Issue3836Mapper.To map(Issue3836Mapper.FromA from);

    @Mapping(source = "b", target = "to")
    Issue3836Mapper.To map(Issue3836Mapper.FromB fromB);

    @SubclassMapping(source = Issue3836Mapper.FromA.class, target = Issue3836Mapper.To.class)
    @SubclassMapping(source = Issue3836Mapper.FromB.class, target = Issue3836Mapper.To.class)
    Issue3836Mapper.To map(Issue3836Mapper.From from);
}
