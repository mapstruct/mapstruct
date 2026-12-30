/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3728;

public class BeanDtoWithDeep {

    private int attr1;
    private DeepBean deep;
    private int c;

    public int getAttr1() {
        return attr1;
    }

    public void setAttr1(int attr1) {
        this.attr1 = attr1;
    }

    public DeepBean getDeep() {
        return deep;
    }

    public void setDeep(DeepBean deep) {
        this.deep = deep;
    }

    public int getC() {
        return c;
    }

    public void setC(int c) {
        this.c = c;
    }
}
