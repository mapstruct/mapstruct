/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3728;

public class NestedDeepBean {

    private DeepBean deep;

    public DeepBean getDeep() {
        return deep;
    }

    public void setDeep(DeepBean deep) {
        this.deep = deep;
    }
}
