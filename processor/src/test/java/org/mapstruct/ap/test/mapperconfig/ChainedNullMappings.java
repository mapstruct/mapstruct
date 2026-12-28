/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import java.util.List;
import java.util.Map;

import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.MapMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ChainedNullMappings {

    public interface CollectionMappings {
        List<String> mapList(List<String> source);

        Map<String, String> mapMap(Map<String, String> source);
    }

    @MapperConfig(
        nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        nullValueMapMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    public interface Root {
    }

    @MapperConfig(config = Root.class)
    public interface Child {
    }

    @MapperConfig(config = Root.class, nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    public interface GeneralOverride {
    }

    @MapperConfig(
        config = Root.class,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL,
        nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT
    )
    public interface SpecificOverride {
    }

    @Mapper(config = Child.class)
    public interface InheritedMapper extends CollectionMappings {

        void update(PaymentSource source, @MappingTarget PaymentTarget target);

        @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
        @Mapping(
            target = "description",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL
        )
        void updateWithOverrides(PaymentSource source, @MappingTarget PaymentTarget target);
    }

    @Mapper(config = GeneralOverride.class)
    public interface GeneralOverrideMapper extends CollectionMappings {
    }

    @Mapper(config = SpecificOverride.class)
    public interface SpecificOverrideMapper extends CollectionMappings {
    }

    @Mapper(config = GeneralOverride.class, nullValueMapMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    public interface LocalOverrideMapper extends CollectionMappings {

        Map<String, String> localMap(Map<String, String> source);

        @Override
        @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
        List<String> mapList(List<String> source);

        @Override
        @MapMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
        Map<String, String> mapMap(Map<String, String> source);
    }

}
