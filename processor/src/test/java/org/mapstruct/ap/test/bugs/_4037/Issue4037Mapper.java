/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4037;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue4037Mapper {

    Issue4037Mapper INSTANCE = Mappers.getMapper( Issue4037Mapper.class );

    @Mapping(target = "browserId", source = "source.info.browserId")
    @Mapping(target = "country", source = "source.info.country")
    Target map(Source source, String slotId);

    @Condition
    default boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    class Source {
        private final Info info;

        public Source(Info info) {
            this.info = info;
        }

        public Info getInfo() {
            return info;
        }
    }

    class Info {
        private final Integer browserId;
        private final String country;

        public Info(Integer browserId, String country) {
            this.browserId = browserId;
            this.country = country;
        }

        public Integer getBrowserId() {
            return browserId;
        }

        public String getCountry() {
            return country;
        }
    }

    class Target {
        private Integer browserId;
        private String country;
        private String slotId;

        public Integer getBrowserId() {
            return browserId;
        }

        public void setBrowserId(Integer browserId) {
            this.browserId = browserId;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getSlotId() {
            return slotId;
        }

        public void setSlotId(String slotId) {
            this.slotId = slotId;
        }
    }
}
