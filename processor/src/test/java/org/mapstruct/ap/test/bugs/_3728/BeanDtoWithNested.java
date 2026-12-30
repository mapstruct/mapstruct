/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3728;

public class BeanDtoWithNested {

    private int attr1;
    private NestedBean nested;
    private int attr21;

    public int getAttr1() {
        return attr1;
    }

    public void setAttr1(int attr1) {
        this.attr1 = attr1;
    }

    public NestedBean getNested() {
        return nested;
    }

    public void setNested(NestedBean nested) {
        this.nested = nested;
    }

    public int getAttr21() {
        return attr21;
    }

    public void setAttr21(int attr21) {
        this.attr21 = attr21;
    }
}
