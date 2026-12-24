/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.processor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.mapstruct.ap.internal.util.ElementUtils;
import org.mapstruct.ap.internal.util.TypeUtils;
import org.mapstruct.ap.spi.TypeHierarchyErroneousException;

/**
 * Collects prototype methods from the Java hierarchies of the explicitly referenced mapper configurations.
 */
final class PrototypeMethodCollector {

    private final ElementUtils elementUtils;
    private final TypeUtils typeUtils;

    PrototypeMethodCollector(ElementUtils elementUtils, TypeUtils typeUtils) {
        this.elementUtils = elementUtils;
        this.typeUtils = typeUtils;
    }

    List<PrototypeMethod> collect(List<DeclaredType> configTypes) {
        boolean chained = configTypes.size() > 1;
        List<PrototypeMethod> methods = new ArrayList<>();
        for ( int i = 0; i < configTypes.size(); i++ ) {
            DeclaredType configType = configTypes.get( i );
            // ECJ can expose Parent<S, T> for Parent.class in a compiled @MapperConfig.
            if ( i > 0 && !configType.getTypeArguments().isEmpty() ) {
                configType = (DeclaredType) typeUtils.erasure( configType );
            }
            TypeElement configElement = asTypeElement( configType );
            Map<TypeElement, DeclaredType> hierarchy = chained ? javaHierarchy( configType ) : Collections.emptyMap();
            for ( ExecutableElement method : elementUtils.getAllEnclosedExecutableElements( configElement ) ) {
                // A default method may override an abstract prototype visible through another configuration.
                if ( !method.getModifiers().contains( Modifier.STATIC ) && ( chained || !method.isDefault() ) ) {
                    methods.add( new PrototypeMethod( configType, method, hierarchy ) );
                }
            }
        }

        return chained ? resolveVisiblePrototypes( methods ) : methods;
    }

    private Map<TypeElement, DeclaredType> javaHierarchy(DeclaredType root) {
        Map<TypeElement, DeclaredType> hierarchy = new HashMap<>();
        Deque<DeclaredType> remaining = new ArrayDeque<>();
        remaining.add( root );
        while ( !remaining.isEmpty() ) {
            DeclaredType type = remaining.removeFirst();
            if ( hierarchy.putIfAbsent( asTypeElement( type ), type ) != null ) {
                continue;
            }

            for ( TypeMirror supertype : typeUtils.directSupertypes( type ) ) {
                if ( supertype.getKind() == TypeKind.ERROR ) {
                    throw new TypeHierarchyErroneousException( supertype );
                }
                if ( supertype.getKind() == TypeKind.DECLARED ) {
                    remaining.add( (DeclaredType) supertype );
                }
            }
        }
        return hierarchy;
    }

    private List<PrototypeMethod> resolveVisiblePrototypes(List<PrototypeMethod> methods) {
        Map<String, List<PrototypeMethod>> methodsByName = new HashMap<>();
        for ( PrototypeMethod method : methods ) {
            String name = method.executable.getSimpleName().toString();
            methodsByName.computeIfAbsent( name, key -> new ArrayList<>() ).add( method );
        }

        Map<ExecutableElement, List<DeclaredType>> seenDeclarations = new HashMap<>();
        List<PrototypeMethod> result = new ArrayList<>();
        for ( PrototypeMethod method : methods ) {
            if ( method.executable.isDefault() ) {
                continue;
            }

            List<DeclaredType> seenTypes = seenDeclarations.computeIfAbsent(
                method.executable,
                key -> new ArrayList<>()
            );
            DeclaredType declaringType = method.declaringType();
            if ( seenTypes.stream().noneMatch( type -> typeUtils.isSameType( type, declaringType ) ) ) {
                seenTypes.add( declaringType );
                String name = method.executable.getSimpleName().toString();
                collectVisiblePrototype( method, methodsByName.get( name ), result );
            }
        }
        return result;
    }

    private void collectVisiblePrototype(PrototypeMethod method, List<PrototypeMethod> sameNameMethods,
                                         List<PrototypeMethod> result) {
        for ( PrototypeMethod candidate : sameNameMethods ) {
            if ( method.raw && method.executable.equals( candidate.executable ) && !candidate.raw ) {
                method.specializations.add( candidate.executable );
            }
            else if ( overrides( candidate, method ) ) {
                if ( !method.raw || !candidate.executable.getModifiers().contains( Modifier.ABSTRACT ) ) {
                    return;
                }
                // Mapping methods with broader types may still need the explicitly referenced parent.
                method.specializations.add( candidate.executable );
            }
        }
        result.add( method );
    }

    private boolean overrides(PrototypeMethod overrider, PrototypeMethod overridden) {
        if ( overrider.configType.asElement().equals( overridden.configType.asElement() )
            || overrider.executable.equals( overridden.executable ) ) {
            return false;
        }

        // An inherited class method can implement an interface introduced only by the configuration.
        TypeElement configElement = asTypeElement( overrider.configType );
        TypeElement overriddenOwner = (TypeElement) overridden.executable.getEnclosingElement();
        DeclaredType overriddenType = overrider.hierarchy.get( overriddenOwner );
        return overriddenType != null
            && ( overridden.raw || typeUtils.isSameType( overriddenType, overridden.declaringType() ) )
            && canHaveSameSignature( overrider.executable, overridden.executable )
            && elementUtils.overrides( overrider.executable, overridden.executable, configElement );
    }

    private boolean canHaveSameSignature(ExecutableElement first, ExecutableElement second) {
        List<? extends VariableElement> firstParameters = first.getParameters();
        List<? extends VariableElement> secondParameters = second.getParameters();
        if ( firstParameters.size() != secondParameters.size() ) {
            return false;
        }

        for ( int i = 0; i < firstParameters.size(); i++ ) {
            TypeMirror left = firstParameters.get( i ).asType();
            TypeMirror right = secondParameters.get( i ).asType();
            // Substitution can change a type variable, but never the declaration of a class or interface.
            if ( left.getKind() == TypeKind.DECLARED && right.getKind() == TypeKind.DECLARED
                && !typeUtils.asElement( left ).equals( typeUtils.asElement( right ) ) ) {
                return false;
            }
        }
        return true;
    }

    private static TypeElement asTypeElement(DeclaredType type) {
        return (TypeElement) type.asElement();
    }

    static final class PrototypeMethod {

        private final DeclaredType configType;
        private final ExecutableElement executable;
        private final Map<TypeElement, DeclaredType> hierarchy;
        private final boolean raw;
        private final Set<ExecutableElement> specializations;

        private PrototypeMethod(DeclaredType configType, ExecutableElement executable,
                                Map<TypeElement, DeclaredType> hierarchy) {
            this.configType = configType;
            this.executable = executable;
            this.hierarchy = hierarchy;
            DeclaredType declaringType = declaringType();
            this.raw = declaringType != null && declaringType.getTypeArguments().isEmpty()
                && !asTypeElement( declaringType ).getTypeParameters().isEmpty();
            this.specializations = raw ? new HashSet<>() : Collections.emptySet();
        }

        private DeclaredType declaringType() {
            return hierarchy.get( executable.getEnclosingElement() );
        }

        Set<ExecutableElement> getSpecializations() {
            return specializations;
        }

        DeclaredType getConfigType() {
            return configType;
        }

        ExecutableElement getExecutable() {
            return executable;
        }
    }

}
