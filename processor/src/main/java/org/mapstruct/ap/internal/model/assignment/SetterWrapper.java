/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.assignment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.mapstruct.ap.internal.model.common.Assignment;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.util.accessor.Nullability;

/**
 * Wraps the assignment in a target setter.
 *
 * @author Sjaak Derksen
 */
public class SetterWrapper extends AssignmentWrapper {

    private final List<Type> thrownTypesToExclude;
    private final NullHandling nullHandling;
    private final boolean mustCastForNull;
    private final Type nullCastType;
    private final String targetVariableName;
    private final Type returnType;

    //CHECKSTYLE:OFF
    public SetterWrapper(Assignment rhs,
                         List<Type> thrownTypesToExclude,
                         boolean fieldAssignment,
                         NullHandling nullHandling,
                         boolean mustCastForNull,
                         Type nullCastType,
                         String targetVariableName,
                         Type returnType) {
    //CHECKSTYLE:ON
        super( rhs, fieldAssignment );
        this.thrownTypesToExclude = thrownTypesToExclude;
        this.nullHandling = nullHandling;
        this.mustCastForNull = mustCastForNull;
        this.nullCastType = nullCastType;
        this.targetVariableName = targetVariableName;
        this.returnType = returnType;
    }

    public SetterWrapper(Assignment rhs, List<Type> thrownTypesToExclude, boolean fieldAssignment  ) {
        super( rhs, fieldAssignment );
        this.thrownTypesToExclude = thrownTypesToExclude;
        this.nullHandling = NullHandling.none();
        this.mustCastForNull = false;
        this.nullCastType = null;
        this.targetVariableName = null;
        this.returnType = null;
    }

    @Override
    public List<Type> getThrownTypes() {
        List<Type> parentThrownTypes = super.getThrownTypes();
        List<Type> result = new ArrayList<>( parentThrownTypes );
        for ( Type thrownTypeToExclude : thrownTypesToExclude ) {
            for ( Type parentThrownType : parentThrownTypes ) {
                if ( parentThrownType.isAssignableTo( thrownTypeToExclude ) ) {
                    result.remove( parentThrownType );
                }
            }
        }
        return result;
    }

    @Override
    public Set<Type> getImportTypes() {
        Set<Type> imported = new HashSet<>( super.getImportTypes() );
        if ( nullHandling.isImportForNull() && isMustCastForNull() ) {
            imported.add( nullCastType );
        }
        if ( nullHandling.isImportForDefault() && nullCastType.getImplementationType() != null ) {
            imported.addAll( nullCastType.getImplementationType().getImportTypes() );
        }
        if ( nullHandling.isImportForDefault() && nullCastType.isEnumSet() ) {
            imported.addAll( nullCastType.getImportTypes() );
        }
        if ( nullHandling.getValueCheck() != null ) {
            imported.add( returnType );
        }
        return imported;
    }

    public NullHandling getNullHandling() {
        return nullHandling;
    }

    public boolean isMustCastForNull() {
        return mustCastForNull;
    }

    @Override
    public Nullability getSourceNullability() {
       return Nullability.voidNullability();
    }

    public String getTargetVariableName() {
        return targetVariableName;
    }

    public Type getTargetType() {
        return returnType;
    }

}
