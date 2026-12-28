/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4038;

import java.util.List;

public class Source {

    private List<String> items;
    private List<String> moreItems;
    private List<Integer> teeth;
    private List<Integer> moreTeeth;

    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    public List<String> getMoreItems() {
        return moreItems;
    }

    public void setMoreItems(List<String> moreItems) {
        this.moreItems = moreItems;
    }

    public List<Integer> getTeeth() {
        return teeth;
    }

    public void setTeeth(List<Integer> teeth) {
        this.teeth = teeth;
    }

    public List<Integer> getMoreTeeth() {
        return moreTeeth;
    }

    public void setMoreTeeth(List<Integer> moreTeeth) {
        this.moreTeeth = moreTeeth;
    }
}
