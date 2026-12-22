/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3552;

import java.util.EnumMap;
import java.util.EnumSet;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author Filip Hrisafov
 */
@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
public interface Issue3552EnumMapper {

    Issue3552EnumMapper INSTANCE = Mappers.getMapper( Issue3552EnumMapper.class );

    void update(Source source, @MappingTarget Target target);

    void update(Source source, @MappingTarget TargetWithGetters target);

    enum Color {
        RED
    }

    class Source {
        public EnumSet<Color> getColors() {
            return null;
        }

        public EnumMap<Color, String> getNames() {
            return null;
        }
    }

    class Target {
        protected EnumSet<Color> colors = EnumSet.of( Color.RED );
        protected EnumMap<Color, String> names = new EnumMap<>( Color.class );

        public void setColors(EnumSet<Color> colors) {
            this.colors = colors;
        }

        public void setNames(EnumMap<Color, String> names) {
            this.names = names;
        }
    }

    class TargetWithGetters extends Target {
        public EnumSet<Color> getColors() {
            return colors;
        }

        public EnumMap<Color, String> getNames() {
            return names;
        }
    }
}
