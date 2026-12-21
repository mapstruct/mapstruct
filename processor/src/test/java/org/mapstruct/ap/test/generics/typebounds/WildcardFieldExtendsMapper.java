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
public abstract class WildcardFieldExtendsMapper {

    public static final WildcardFieldExtendsMapper INSTANCE = Mappers.getMapper( WildcardFieldExtendsMapper.class );

    @Mapping( target = "object", source = "object" )
    public abstract Target map(FieldSource<?> source);

    @Mapping( target = "object", source = "contained.object" )
    public abstract Target map(FieldSourceContainer source);

    String mapToString(Wildcard rawData) {
        return rawData.getContents();
    }

    //CHECKSTYLE:OFF
    public static class FieldSource<T extends Wildcard> {
        public T object;
    }

    public static class FieldSourceContainer {
        public FieldSource<?> contained;
    }
    //CHECKSTYLE:ON
}
