/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4038;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class TargetWithBuilder {

    private final List<String> items;
    private final List<String> moreItems;

    private TargetWithBuilder(Builder builder) {
        this.items = Collections.unmodifiableList( new ArrayList<>( builder.items ) );
        this.moreItems = builder.moreItems == null ? null : Collections.unmodifiableList( builder.moreItems );
    }

    public static Builder builder() {
        return new Builder();
    }

    public List<String> getItems() {
        return items;
    }

    public List<String> getMoreItems() {
        return moreItems;
    }

    public static class Builder {

        private final List<String> items = new ArrayList<>();
        private List<String> moreItems;

        public Builder addItem(String item) {
            this.items.add( item );
            return this;
        }

        public Builder items(Collection<? extends String> items) {
            this.items.addAll( items );
            return this;
        }

        public Builder moreItems(List<String> moreItems) {
            this.moreItems = moreItems;
            return this;
        }

        public TargetWithBuilder build() {
            return new TargetWithBuilder( this );
        }
    }
}
