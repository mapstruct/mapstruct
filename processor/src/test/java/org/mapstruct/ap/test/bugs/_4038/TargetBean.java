/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4038;

import java.util.ArrayList;
import java.util.List;

public class TargetBean {

    private List<String> items = new ArrayList<>();
    private List<String> moreItems;
    private final List<Integer> teeth = new ArrayList<>();
    private List<Integer> moreTeeth;

    private boolean itemAdderCalled;
    private boolean itemsSetterCalled;
    private boolean moreItemsSetterCalled;
    private boolean teethAdderCalled;
    private boolean moreTeethSetterCalled;

    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.itemsSetterCalled = true;
        this.items = items;
    }

    public void addItem(String item) {
        this.itemAdderCalled = true;
        this.items.add( item );
    }

    public List<String> getMoreItems() {
        return moreItems;
    }

    public void setMoreItems(List<String> moreItems) {
        this.moreItemsSetterCalled = true;
        this.moreItems = moreItems;
    }

    public List<Integer> getTeeth() {
        return teeth;
    }

    public void addTeeth(Integer tooth) {
        this.teethAdderCalled = true;
        this.teeth.add( tooth );
    }

    public List<Integer> getMoreTeeth() {
        return moreTeeth;
    }

    public void setMoreTeeth(List<Integer> moreTeeth) {
        this.moreTeethSetterCalled = true;
        this.moreTeeth = moreTeeth;
    }

    public boolean isItemAdderCalled() {
        return itemAdderCalled;
    }

    public boolean isItemsSetterCalled() {
        return itemsSetterCalled;
    }

    public boolean isMoreItemsSetterCalled() {
        return moreItemsSetterCalled;
    }

    public boolean isTeethAdderCalled() {
        return teethAdderCalled;
    }

    public boolean isMoreTeethSetterCalled() {
        return moreTeethSetterCalled;
    }
}
