/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.NullValueMappingStrategy;

@Mapper(config = GenericIterableMapper.Config.class)
public interface GenericIterableMapper {

    @MapperConfig
    interface Parent<S extends Serializable & Iterable<String>> {
        @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
        List<String> template(S source);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<ArrayList<String>> {
    }

    @InheritConfiguration(name = "template")
    List<String> map(ArrayList<String> source);
}
