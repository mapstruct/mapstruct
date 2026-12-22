/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.generics.typebounds.jdk17;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public abstract class WildcardRecordExtendsMapper {

    public static final WildcardRecordExtendsMapper INSTANCE = Mappers.getMapper( WildcardRecordExtendsMapper.class );

    @Mapping( target = "data", source = "data" )
    public abstract TargetRecord map(SourceRecord<?> source);

    @Mapping( target = "data", source = "contained.data" )
    public abstract TargetRecord map(SourceRecordContainer source);

    String mapToString(Bound bound) {
        return bound.contents();
    }

    public interface Bound {
        String contents();
    }

    public record BoundImpl(String contents) implements Bound {
    }

    public record SourceRecord<T extends Bound>(T data) {
    }

    public record SourceRecordContainer(SourceRecord<?> contained) {
    }

    public record TargetRecord(String data) {
    }
}
