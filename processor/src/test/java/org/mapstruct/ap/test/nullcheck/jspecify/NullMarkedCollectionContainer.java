/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.jspecify;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.NullMarked;

@NullMarked
public class NullMarkedCollectionContainer {

    public enum SampleEnum {
        A, B
    }

    private List<String> list = List.of();
    private Map<String, String> map = Map.of();
    private EnumSet<SampleEnum> enumSet = EnumSet.noneOf( SampleEnum.class );

    public List<String> getList() {
        return list;
    }

    public void setList(List<String> list) {
        this.list = list;
    }

    public Map<String, String> getMap() {
        return map;
    }

    public void setMap(Map<String, String> map) {
        this.map = map;
    }

    public EnumSet<SampleEnum> getEnumSet() {
        return enumSet;
    }

    public void setEnumSet(EnumSet<SampleEnum> enumSet) {
        this.enumSet = enumSet;
    }
}
