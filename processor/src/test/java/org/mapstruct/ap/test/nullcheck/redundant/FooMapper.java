/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.redundant;

import java.util.Optional;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper
public interface FooMapper {

    FooMapper INSTANCE = Mappers.getMapper( FooMapper.class );

    void updateFoo(FooSource input, @MappingTarget FooTarget toUpdate, boolean baz);

    void updateFoo(FooSource input, @MappingTarget FooTarget toUpdate, boolean baz, int bay);

    FooTarget getUpdatedFooTarget(FooSource input, @MappingTarget FooTarget toUpdate, boolean baz);

    @Mapping(source = "input.nested.bar", target = "bar")
    @Mapping(target = "qux", ignore = true)
    FooTarget map(FooSourceNested input, @MappingTarget FooTarget toUpdate, boolean baz);

    // Guard clause covers the only nullable parameter, also when it maps several properties
    FooTarget create(FooSource input, boolean baz);

    FooImmutableTarget createImmutable(FooSource input, boolean baz);

    // No guard clause with RETURN_DEFAULT, so the property checks must stay
    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    FooTarget createWithDefault(FooSource input, boolean baz);

    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    FooImmutableTarget createImmutableWithDefault(FooSource input, boolean baz);

    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    @Mapping(target = "qux", ignore = true)
    FooTarget createBarWithDefault(FooSource input, boolean baz);

    // The Optional is unwrapped inside its presence check, so the check must stay
    void updateFromOptional(Optional<FooSource> input, @MappingTarget FooTarget toUpdate, boolean baz);

    @Mapping(target = "qux", ignore = true)
    void updateBarFromOptional(Optional<FooSource> input, @MappingTarget FooTarget toUpdate, boolean baz);

    // The guard clause only returns when both are null, so each parameter keeps its check
    @Mapping(target = "bar", source = "first.bar")
    @Mapping(target = "qux", source = "second.qux")
    FooTarget merge(FooSource first, FooSource second);
}
