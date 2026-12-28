/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model;

import java.util.List;
import java.util.Set;

import org.mapstruct.ap.internal.model.common.NewInstanceCreation;
import org.mapstruct.ap.internal.model.common.Type;

/**
 * Initializes the map containing the explicitly configured keys.
 */
public class MapKeyMappingConstructorFragment extends SupportingConstructorFragment {

    private final NewInstanceCreation creation;
    private final List<KeyMapping> mappings;

    public MapKeyMappingConstructorFragment(String name, Type type, List<KeyMapping> mappings) {
        super( name, MapKeyMappingConstructorFragment.class );
        this.creation = NewInstanceCreation.forType( type );
        this.mappings = mappings;
    }

    public NewInstanceCreation getCreation() {
        return creation;
    }

    public List<KeyMapping> getMappings() {
        return mappings;
    }

    @Override
    public Set<Type> getImportTypes() {
        return creation.getImportTypes();
    }

    public static class KeyMapping {
        private final String source;
        private final String target;

        public KeyMapping(String source, String target) {
            this.source = source;
            this.target = target;
        }

        public String getSource() {
            return source;
        }

        public String getTarget() {
            return target;
        }
    }
}
