/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.assignment;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.mapstruct.ap.internal.model.common.Assignment;
import org.mapstruct.ap.internal.model.common.NewInstanceCreation;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.model.common.TypeFactory;

/**
 * This wrapper handles the situation where an assignment is done via the setter. Whether the value is copied and
 * whether it is checked are independent of each other.
 *
 * @author Sjaak Derksen
 */
public class SetterWrapperForCollectionsAndMaps extends WrapperForCollectionsAndMaps {

    private final Type targetType;
    private final TypeFactory typeFactory;
    private final NewInstanceCreation newInstance;
    private final NullHandling nullHandling;
    private final boolean copy;
    private final boolean mustCastForNull;

    public SetterWrapperForCollectionsAndMaps(Assignment decoratedAssignment,
        List<Type> thrownTypesToExclude,
        Type targetType,
        String nullCheckLocalVarName,
        TypeFactory typeFactory,
        boolean fieldAssignment,
        NullHandling nullHandling,
        boolean copy,
        boolean mustCastForNull) {
        super(
            decoratedAssignment,
            thrownTypesToExclude,
            targetType,
            nullCheckLocalVarName,
            fieldAssignment
        );
        this.targetType = targetType;
        this.typeFactory = typeFactory;
        this.newInstance = NewInstanceCreation.forType( targetType );
        this.nullHandling = nullHandling;
        this.copy = copy;
        this.mustCastForNull = mustCastForNull;
    }

    @Override
    public Set<Type> getImportTypes() {
        Set<Type> imported = new HashSet<>( super.getImportTypes() );
        if ( copy ) {
            imported.addAll( newInstance.getImportTypes() );
            if ( isEnumSet() ) {
                imported.add( typeFactory.getType( EnumSet.class ) );
            }
        }
        if ( isNullCheckLocalVarNeeded() ) {
            imported.addAll( getNullCheckLocalVarType().getImportTypes() );
        }
        if ( nullHandling.isImportForDefault() ) {
            imported.addAll( isEnumSet() ? targetType.getImportTypes() : newInstance.getImportTypes() );
        }
        if ( nullHandling.isImportForNull() && mustCastForNull ) {
            imported.addAll( targetType.getImportTypes() );
        }
        return imported;
    }

    public NewInstanceCreation getNewInstance() {
        return newInstance;
    }

    /**
     * @return whether the target gets its own copy of the collection or map
     */
    public boolean isCopy() {
        return copy;
    }

    /**
     * @return whether the evaluated collection or map has to be stored in a variable, before it is passed to the setter
     */
    public boolean isNullCheckLocalVarNeeded() {
        return copy || nullHandling.getValueCheck() != null;
    }

    public boolean isEnumSet() {
        return targetType.isEnumSet();
    }

    public NullHandling getNullHandling() {
        return nullHandling;
    }

    public boolean isMustCastForNull() {
        return mustCastForNull;
    }
}
