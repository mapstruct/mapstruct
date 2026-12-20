/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3552;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue3552Mapper {

    Issue3552Mapper INSTANCE = Mappers.getMapper( Issue3552Mapper.class );

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    void update(Source source, @MappingTarget Builder builder);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateIgnoringNull(Source source, @MappingTarget Builder builder);

    class Source {
        public List<String> getPhotos() {
            return null;
        }
    }

    class Builder {
        private List<String> photos;

        public Builder photos(List<String> value) {
            photos = value;
            return this;
        }

        public List<String> build() {
            return photos;
        }
    }
}
