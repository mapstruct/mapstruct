package org.mapstruct.ap.test.bugs._4132;

import org.mapstruct.Mapper;

@Mapper
public interface Issue4132Mapper {
    class Target {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    class Source {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
    Target from(Source source);
}
