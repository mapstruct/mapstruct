/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.ExecutableType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;
import javax.lang.model.type.WildcardType;

import org.mapstruct.ap.internal.util.accessor.Accessor;
import org.mapstruct.ap.internal.util.accessor.ElementAccessor;
import org.mapstruct.ap.internal.util.accessor.Nullability;
import org.mapstruct.ap.internal.util.accessor.NullabilityResolver;
import org.mapstruct.ap.internal.util.accessor.ReadAccessor;

import static org.mapstruct.ap.internal.util.Collections.first;
import static org.mapstruct.ap.internal.util.accessor.AccessorType.ADDER;
import static org.mapstruct.ap.internal.util.accessor.AccessorType.SETTER;

/**
 * Filter methods for working with {@link Element} collections.
 *
 * @author Gunnar Morling
 * @author Filip Hrisafov
 */
public class Filters {

    private static final Method RECORD_COMPONENTS_METHOD;

    static {
        Method recordComponentsMethod;
        try {
            recordComponentsMethod = TypeElement.class.getMethod( "getRecordComponents" );
        }
        catch ( NoSuchMethodException e ) {
            recordComponentsMethod = null;
        }
        RECORD_COMPONENTS_METHOD = recordComponentsMethod;
    }

    private final AccessorNamingUtils accessorNaming;
    private final TypeUtils typeUtils;
    private final NullabilityResolver nullabilityResolver;
    private final TypeMirror typeMirror;

    public Filters(AccessorNamingUtils accessorNaming, TypeUtils typeUtils, NullabilityResolver nullabilityResolver,
                   TypeMirror typeMirror) {
        this.accessorNaming = accessorNaming;
        this.typeUtils = typeUtils;
        this.nullabilityResolver = nullabilityResolver;
        this.typeMirror = typeMirror;
    }

    public List<ReadAccessor> getterMethodsIn(List<ExecutableElement> elements) {
        return elements.stream()
            .filter( accessorNaming::isGetterMethod )
            .map( method -> ReadAccessor.fromGetter( method, getReturnType( method ), nullabilityResolver ) )
            .collect( Collectors.toCollection( LinkedList::new ) );
    }

    @SuppressWarnings("unchecked")
    public List<VariableElement> recordComponentsIn(TypeElement typeElement) {
        if ( RECORD_COMPONENTS_METHOD == null ) {
            return java.util.Collections.emptyList();
        }

        try {
            return (List<VariableElement>) RECORD_COMPONENTS_METHOD.invoke( typeElement );
        }
        catch ( IllegalAccessException | InvocationTargetException e ) {
            return java.util.Collections.emptyList();
        }
    }

    public Map<String, ReadAccessor> recordAccessorsIn(Collection<VariableElement> recordComponents) {
        if ( recordComponents.isEmpty() ) {
            return java.util.Collections.emptyMap();
        }
        Map<String, ReadAccessor> recordAccessors = new LinkedHashMap<>();
        for ( VariableElement recordComponent : recordComponents ) {
            recordAccessors.put(
                recordComponent.getSimpleName().toString(),
                ReadAccessor.fromRecordComponent(
                    recordComponent,
                    typeUtils.asMemberOf( (DeclaredType) typeMirror, recordComponent ),
                    nullabilityResolver
                )
            );
        }

        return recordAccessors;
    }

    private TypeMirror getReturnType(ExecutableElement executableElement) {
        TypeMirror returnType = getMethodAsMemberOfDefiningClass( executableElement ).getReturnType();
        if ( returnType.getKind() == TypeKind.WILDCARD ) {
            // we got 2 versions of wildcards: '?' or '? extends ...'
            if ( ( (WildcardType) returnType ).getExtendsBound() != null ) {
                // in case of '? extends ...' we want to return the '...' part.
                return ( (WildcardType) returnType ).getExtendsBound();
            }
            // in case of just '?', we want to look at the original methods return type and see if that one has an
            // upperbound, for example: <T extends ...> in that case we want to return the '...' here. The
            // getUpperBound() method handles this for us, in case of no extends it will return the TypeMirror for the
            // Object class.
            return ( (TypeVariable) executableElement.getReturnType() ).getUpperBound();
        }
        if ( returnType.getKind() == TypeKind.TYPEVAR ) {
            // using <TYPEVAR extends ...> directly is not supported yet.
            return ( (TypeVariable) executableElement.getReturnType() ).getUpperBound();
        }
        return returnType;
    }

    public interface FieldAccessorCreator <R> {
        R create(VariableElement variableElement, TypeMirror accessedType, Nullability nullability);
    }

    public <T> List<T> fieldsIn(List<VariableElement> accessors, FieldAccessorCreator<T> creator,
                                NullabilityResolver nullabilityResolver) {
        return accessors.stream()
            .filter( Fields::isFieldAccessor )
            .map( variableElement -> creator.create( variableElement, getWithinContext( variableElement ),
                    nullabilityResolver.getFieldNullability( variableElement ) ) )
            .collect( Collectors.toCollection( LinkedList::new ) );
    }

    public List<ExecutableElement> presenceCheckMethodsIn(List<ExecutableElement> elements) {
        return elements.stream()
            .filter( accessorNaming::isPresenceCheckMethod )
            .collect( Collectors.toCollection( LinkedList::new ) );
    }

    public List<Accessor> setterMethodsIn(List<ExecutableElement> elements) {
        return elements.stream()
            .filter( accessorNaming::isSetterMethod )
            .map( method -> new ElementAccessor( method, getFirstParameter( method ), SETTER,
                    nullabilityResolver.getParameterNullability( method.getParameters().get( 0 ) ) ) )
            .collect( Collectors.toCollection( LinkedList::new ) );
    }

    private TypeMirror getFirstParameter(ExecutableElement executableElement) {
        return first( getMethodAsMemberOfDefiningClass( executableElement ).getParameterTypes() );
    }

    private ExecutableType getMethodAsMemberOfDefiningClass( ExecutableElement executableElement ) {
        return (ExecutableType) typeUtils.asMemberOf( (DeclaredType) typeMirror, executableElement );
    }

    private TypeMirror getWithinContext( VariableElement variableElement ) {
        return typeUtils.asMemberOf( (DeclaredType) typeMirror, variableElement );
    }

    public List<Accessor> adderMethodsIn(List<ExecutableElement> elements) {
        return elements.stream()
            .filter( accessorNaming::isAdderMethod )
            .map( method -> new ElementAccessor( method, getFirstParameter( method ), ADDER,
                    nullabilityResolver.getParameterNullability( method.getParameters().get( 0 ) ) ) )
            .collect( Collectors.toCollection( LinkedList::new ) );
    }
}
