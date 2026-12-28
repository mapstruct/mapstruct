/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.util.accessor;

import java.util.Collections;
import java.util.Set;
import javax.lang.model.element.Element;
import javax.lang.model.element.Modifier;
import javax.lang.model.type.TypeMirror;

/**
 * An {@link Accessor} that puts a value for a key into a Map.
 *
 * @author Chinmay Jha
 */
public class MapEntryWriteAccessor implements Accessor {

    private final Element putMethod;
    private final TypeMirror valueTypeMirror;
    private final String key;

    public MapEntryWriteAccessor(Element putMethod, TypeMirror valueTypeMirror, String key) {
        this.putMethod = putMethod;
        this.valueTypeMirror = valueTypeMirror;
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    @Override
    public TypeMirror getAccessedType() {
        return valueTypeMirror;
    }

    @Override
    public String getSimpleName() {
        return "put";
    }

    @Override
    public Set<Modifier> getModifiers() {
        return Collections.emptySet();
    }

    @Override
    public Element getElement() {
        return putMethod;
    }

    @Override
    public AccessorType getAccessorType() {
        return AccessorType.SETTER;
    }

    @Override
    public Nullability getNullability() {
        return Nullability.hardcodedNullability( Nullability.NullabilityState.NULLABLE );
    }
}
