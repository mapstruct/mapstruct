/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.redundant;

public class FooImmutableTarget {
    private final String bar;
    private final String qux;

    public FooImmutableTarget(String bar, String qux) {
        this.bar = bar;
        this.qux = qux;
    }

    public String getBar() {
        return bar;
    }

    public String getQux() {
        return qux;
    }
}
