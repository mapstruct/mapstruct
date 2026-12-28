/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.IterableMapping;
import org.mapstruct.MapMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;

@Mapper(config = ErroneousGenericLocaleMapper.Config.class)
public interface ErroneousGenericLocaleMapper {

    @MapperConfig
    interface Parent<L extends List<Double>, M extends Map<String, Double>> {
        @IterableMapping(numberFormat = "0.00", locale = "de_DE")
        List<String> list(L values);

        @MapMapping(valueNumberFormat = "0.00", locale = "de_DE")
        Map<String, String> map(M values);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<ArrayList<Double>, HashMap<String, Double>> {
    }

    @InheritConfiguration(name = "list")
    List<String> formatList(List<Double> values);

    @InheritConfiguration(name = "map")
    Map<String, String> formatMap(Map<String, Double> values);
}
