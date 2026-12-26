/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3993;

public class PropertyChangedTracker {

    private boolean changed;

    public void markChanged() {
        this.changed = true;
    }

    public boolean isChanged() {
        return changed;
    }
}
