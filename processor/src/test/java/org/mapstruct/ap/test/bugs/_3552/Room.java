/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3552;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author Filip Hrisafov
 */
public class Room {

    private final String name;
    private final List<String> photos;
    private final List<String> sizes;
    private final List<String> tags;
    private final Map<String, String> attributes;

    private Room(Builder builder) {
        this.name = builder.name;
        this.photos = builder.photos;
        this.sizes = builder.sizes;
        this.tags = builder.tags;
        this.attributes = builder.attributes;
    }

    public String getName() {
        return name;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public List<String> getSizes() {
        return sizes;
    }

    public List<String> getTags() {
        return tags;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String name;
        private List<String> photos;
        private List<String> sizes;
        private List<String> tags;
        private Map<String, String> attributes;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder photos(List<String> photos) {
            this.photos = photos;
            return this;
        }

        public Builder sizes(List<String> sizes) {
            this.sizes = sizes;
            return this;
        }

        public Builder tags(String tags) {
            this.tags = Arrays.asList( tags.split( "," ) );
            return this;
        }

        public Builder tags(List<String> tags) {
            this.tags = tags;
            return this;
        }

        public Builder attributes(Map<String, String> attributes) {
            this.attributes = attributes;
            return this;
        }

        public Room build() {
            return new Room( this );
        }
    }
}
