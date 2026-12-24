/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4038;

import java.util.ArrayList;
import java.util.List;

public class TargetWithGetterOnly {

    private final List<String> items = new ArrayList<>();
    private final List<String> moreItems = new ArrayList<>();

    public List<String> getItems() {
        return items;
    }

    public void addItem(String item) {
        this.items.add( item );
    }

    public List<String> getMoreItems() {
        return moreItems;
    }
}
