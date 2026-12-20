/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.mapstruct.ap.internal.model.common.Parameter;
import org.mapstruct.ap.internal.model.common.PresenceCheck;

/**
 * Consecutive property assignments that share a source parameter and its presence check.
 * Constants and expressions have neither.
 */
public class PropertyMappingGroup {
    private final Parameter source;
    private final PresenceCheck presenceCheck;
    private final List<PropertyMapping> mappings;

    PropertyMappingGroup(Parameter source, PresenceCheck presenceCheck, List<PropertyMapping> mappings) {
        this.source = source;
        this.presenceCheck = presenceCheck;
        this.mappings = mappings;
    }

    static List<PropertyMappingGroup> inDependencyOrder(List<PropertyMapping> mappings, List<Parameter> sources,
                                                       Function<Parameter, PresenceCheck> presenceCheck) {
        List<PropertyMappingGroup> groups = new ArrayList<>();
        PropertyMappingGroup group = null;
        // The mappings are already sorted by dependsOn. Only group adjacent mappings to preserve that order.
        for ( PropertyMapping mapping : mappings ) {
            if ( mapping.isConstructorMapping() ) {
                continue;
            }
            Parameter source = Parameter.getSourceParameter( sources, mapping.getSourceBeanName() );
            if ( group == null || !Objects.equals( group.source, source ) ) {
                PresenceCheck check = source == null ? null : presenceCheck.apply( source );
                group = new PropertyMappingGroup( source, check, new ArrayList<>() );
                groups.add( group );
            }
            group.mappings.add( mapping );
        }
        return groups;
    }

    public Parameter getSource() {
        return source;
    }

    public PresenceCheck getPresenceCheck() {
        return presenceCheck;
    }

    public List<PropertyMapping> getMappings() {
        return mappings;
    }
}
