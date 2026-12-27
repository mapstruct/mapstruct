/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.beanmapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.mapstruct.ap.internal.util.accessor.Accessor;

/**
 * Tracks the unmapped properties of nested source beans that are only partly mapped,
 * e.g. {@code attr2.attr22} when only {@code attr2.attr21} is mapped.
 */
public class NestedSourcePropertiesTracker {

    private final Map<String, Map<String, Accessor>> unprocessedNestedProperties = new LinkedHashMap<>();

    public void markAsProcessed(SourceReference sourceRef, Map<String, Accessor> unprocessedSourceProperties) {
        List<PropertyEntry> propertyEntries = sourceRef.getPropertyEntries();
        if ( propertyEntries.isEmpty() ) {
            return;
        }
        unprocessedSourceProperties.remove( sourceRef.getShallowestPropertyName() );
        if ( propertyEntries.size() == 1 ) {
            // The whole nested bean was mapped, so none of its properties are unmapped
            clear( sourceRef.getParameter().getName(), propertyEntries.get( 0 ).getName() );
            return;
        }
        StringBuilder path = new StringBuilder();
        for ( int i = 0; i < propertyEntries.size() - 1; i++ ) {
            PropertyEntry entry = propertyEntries.get( i );
            if ( path.length() > 0 ) {
                path.append( '.' );
            }
            path.append( entry.getName() );
            String parentPath = path.toString();
            Map<String, Accessor> nestedProperties = unprocessedNestedProperties.computeIfAbsent(
                sourceRef.getParameter().getName() + ':' + parentPath,
                key -> {
                    Map<String, Accessor> properties = new LinkedHashMap<>();
                    entry.getType().getPropertyReadAccessors().forEach(
                        ( name, accessor ) -> properties.put( parentPath + '.' + name, accessor )
                    );
                    return properties;
                }
            );
            nestedProperties.remove( parentPath + '.' + propertyEntries.get( i + 1 ).getName() );
        }
    }

    public void clear(String propertyName) {
        unprocessedNestedProperties.keySet()
            .removeIf( key -> {
                String path = key.substring( key.indexOf( ':' ) + 1 );
                return path.equals( propertyName ) || path.startsWith( propertyName + '.' );
            } );
    }

    public void clear(String parameterName, String propertyName) {
        String prefix = parameterName + ':' + propertyName;
        unprocessedNestedProperties.keySet()
            .removeIf( key -> key.equals( prefix ) || key.startsWith( prefix + '.' ) );
    }

    public void addUnmappedTo(Map<String, Accessor> unmappedSourceProperties, Set<String> ignoredProperties) {
        unprocessedNestedProperties.values().forEach( nestedProperties ->
            nestedProperties.forEach( ( name, accessor ) -> {
                boolean ignored = ignoredProperties.stream()
                    .anyMatch( ignoredName -> name.equals( ignoredName ) || name.startsWith( ignoredName + '.' ) );
                if ( !ignored ) {
                    unmappedSourceProperties.put( name, accessor );
                }
            } )
        );
    }
}
