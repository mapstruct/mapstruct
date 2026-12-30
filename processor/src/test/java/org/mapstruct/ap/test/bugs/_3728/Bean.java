/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3728;

public class Bean {

    private int attr1;
    private NestedBean attr2;

    public int getAttr1() {
        return attr1;
    }

    public void setAttr1(int attr1) {
        this.attr1 = attr1;
    }

    public NestedBean getAttr2() {
        return attr2;
    }

    public void setAttr2(NestedBean attr2) {
        this.attr2 = attr2;
    }
}
