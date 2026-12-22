/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.generics.typebounds;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public abstract class WildcardNestedInheritedOverloadMapper {
    public static final WildcardNestedInheritedOverloadMapper INSTANCE =
        Mappers.getMapper( WildcardNestedInheritedOverloadMapper.class );

    @Mapping( target = "object", source = "contained.object" )
    public abstract Target map(SourceContainerInherited<? extends OtherWildcard> source);

    String mapToString(Wildcard rawData) {
        return rawData.getContents();
    }

    String mapToString(OtherWildcard rawData) {
        return rawData.getContents() + " from other";
    }
}
