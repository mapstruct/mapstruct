/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.util.kotlin;

import java.util.List;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.type.TypeMirror;

/**
 * Information about a type in case it's a Kotlin type.
 *
 * @author Filip Hrisafov
 */
public interface KotlinMetadata {

    boolean isDataClass();

    boolean isSealedClass();

    ExecutableElement determinePrimaryConstructor(List<ExecutableElement> constructors);

    /**
     * Whether the given constructor is a secondary constructor in Kotlin, i.e. it is not the primary constructor of
     * the class. Constructors that are not part of the Kotlin metadata at all (e.g. the overloads generated for
     * {@code @JvmOverloads}) are not considered secondary.
     *
     * @param constructor the constructor to check
     *
     * @return {@code true} if the constructor is a secondary Kotlin constructor, {@code false} otherwise
     */
    boolean isSecondaryConstructor(ExecutableElement constructor);

    List<? extends TypeMirror> getPermittedSubclasses();
}
