/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import org.mapstruct.ap.internal.model.common.Parameter;
import org.mapstruct.ap.internal.model.common.PresenceCheck;
import org.mapstruct.ap.internal.model.presence.JavaExpressionPresenceCheck;
import org.mapstruct.ap.internal.util.Strings;

/**
 * Consecutive property assignments that share a source parameter and its presence check.
 * Constants and expressions have neither.
 */
public class PropertyMappingGroup {
    private final Parameter source;
    private final PresenceCheck presenceCheck;
    private final List<PropertyMapping> mappings;
    private String presenceVariable;

    PropertyMappingGroup(Parameter source, PresenceCheck presenceCheck, List<PropertyMapping> mappings) {
        this.source = source;
        this.presenceCheck = presenceCheck;
        this.mappings = mappings;
    }

    static List<PropertyMappingGroup> inParameterOrder(BeanMappingMethod method, List<PropertyMapping> constants) {
        List<PropertyMappingGroup> groups = new ArrayList<>();
        List<Parameter> sources = method.getSourceParametersNeedingPresenceCheck();
        sources.addAll( method.getSourceParametersNotNeedingPresenceCheck() );
        for ( Parameter source : sources ) {
            List<PropertyMapping> mappings = method.propertyMappingsByParameter( source );
            if ( !mappings.isEmpty() ) {
                groups.add( new PropertyMappingGroup( source, method.getSetterPresenceCheck( source ), mappings ) );
            }
        }
        if ( !constants.isEmpty() ) {
            groups.add( new PropertyMappingGroup( null, null, constants ) );
        }
        return groups;
    }

    static List<PropertyMappingGroup> inDependencyOrder(List<PropertyMapping> mappings, List<Parameter> sources,
                                                       Function<Parameter, PresenceCheck> presenceCheck,
                                                       Collection<String> existingVariableNames) {
        Map<Parameter, PropertyMappingGroup> firstChecks = new HashMap<>();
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
                // A custom condition may be expensive or stateful. Reuse its first result if the source recurs.
                PropertyMappingGroup first = firstChecks.get( source );
                if ( first != null ) {
                    if ( first.presenceVariable == null ) {
                        first.presenceVariable = Strings.getSafeVariableName(
                            source.getName() + "Present", existingVariableNames
                        );
                        existingVariableNames.add( first.presenceVariable );
                    }
                    check = new JavaExpressionPresenceCheck( first.presenceVariable );
                }
                group = new PropertyMappingGroup( source, check, new ArrayList<>() );
                if ( check instanceof MethodReferencePresenceCheck ) {
                    firstChecks.put( source, group );
                }
                groups.add( group );
            }
            group.mappings.add( mapping );
        }
        return groups;
    }

    public Parameter getSource() {
        return source;
    }

    public String getPresenceVariable() {
        return presenceVariable;
    }

    public PresenceCheck getPresenceCheck() {
        return presenceCheck;
    }

    public List<PropertyMapping> getMappings() {
        return mappings;
    }
}
