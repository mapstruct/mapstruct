/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.assignment;

import java.util.HashSet;
import java.util.Set;

import org.mapstruct.ap.internal.model.common.Assignment;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.util.accessor.Nullability;

/**
 * Decorates the assignment as a Map or Collection constructor
 *
 * @author Sjaak Derksen
 */
public class ArrayCopyWrapper extends AssignmentWrapper {

    private final Type arraysType;
    private final Type targetType;
    private final NullHandling nullHandling;

    public ArrayCopyWrapper(Assignment rhs,
                            Type arraysType,
                            Type targetType,
                            boolean fieldAssignment,
                            NullHandling nullHandling) {
        super( rhs, fieldAssignment );
        this.arraysType = arraysType;
        this.targetType = targetType;
        this.nullHandling = nullHandling;
    }

    @Override
    public Set<Type> getImportTypes() {
        Set<Type> imported = new HashSet<>( getAssignment().getImportTypes() );
        imported.add( arraysType );
        imported.add( targetType );
        return imported;
    }

    public NullHandling getNullHandling() {
        return nullHandling;
    }

    @Override
    public Nullability getSourceNullability() {
        return Nullability.voidNullability();
    }
}
