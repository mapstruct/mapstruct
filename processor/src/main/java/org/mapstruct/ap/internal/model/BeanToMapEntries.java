/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.lang.model.type.TypeKind;

import org.mapstruct.ap.internal.model.beanmapping.MappingReference;
import org.mapstruct.ap.internal.model.beanmapping.MappingReferences;
import org.mapstruct.ap.internal.model.beanmapping.SourceReference;
import org.mapstruct.ap.internal.model.common.Parameter;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.model.source.BeanMappingOptions;
import org.mapstruct.ap.internal.model.source.MappingOptions;
import org.mapstruct.ap.internal.model.source.Method;
import org.mapstruct.ap.internal.model.source.SelectionParameters;
import org.mapstruct.ap.internal.util.Message;
import org.mapstruct.ap.internal.util.accessor.Accessor;
import org.mapstruct.ap.internal.util.accessor.ReadAccessor;

/**
 * The entries that a mapping from a bean to a {@code Map<String, ???>} adds to the map. The properties of a target
 * bean are known, but which keys a map gets depends on the source parameters and on the defined mappings.
 *
 * @author Chinmay Jha
 */
class BeanToMapEntries {

    private final Method method;
    private final MappingBuilderContext ctx;
    private final Type mapType;
    private final List<Parameter> beans;

    // The path of each source, e.g. the parameter and the property
    private final Set<List<String>> unusedSources = new LinkedHashSet<>();

    private BeanToMapEntries(Method method, MappingBuilderContext ctx, Type mapType, List<Parameter> beans) {
        this.method = method;
        this.ctx = ctx;
        this.mapType = mapType;
        this.beans = beans;
    }

    /**
     * @return the entries, or {@code null} if the method does not map a bean to a {@code Map<String, ???>}
     */
    static BeanToMapEntries forMethod(Method method, SelectionParameters selectionParameters,
                                      MappingBuilderContext ctx) {
        Type mapType = method.isUpdateMethod() ? method.getResultType() : withoutOptional( method.getResultType() );
        Type typeToMap = method.getReturnType().isVoid() || selectionParameters == null
            || selectionParameters.getResultType() == null ?
            mapType :
            ctx.getTypeFactory().getType( selectionParameters.getResultType() );
        boolean isDispatchedToSubclassMappings =
            typeToMap.isAbstract() && !method.getOptions().getSubclassMappings().isEmpty();
        List<Parameter> beans = method.getSourceParameters().stream()
            .filter( parameter -> isBean( withoutOptional( parameter.getType() ), ctx ) )
            .collect( Collectors.toList() );
        if ( beans.isEmpty() || isDispatchedToSubclassMappings || method instanceof ForgedMethod
            || !isJavaUtilType( typeToMap ) || !hasStringKeysAndKnownValues( mapType ) ) {
            return null;
        }
        return new BeanToMapEntries( method, ctx, mapType, beans );
    }

    /**
     * Any other map type can have own properties, and is mapped like a bean.
     */
    private static boolean isJavaUtilType(Type type) {
        return type.getPackageName() != null && type.getPackageName().startsWith( "java.util" );
    }

    private static boolean hasStringKeysAndKnownValues(Type type) {
        if ( !type.hasStringMapSignature() ) {
            return false;
        }
        TypeKind valueKind = type.getTypeParameters().get( 1 ).getTypeMirror().getKind();
        return valueKind != TypeKind.WILDCARD && valueKind != TypeKind.TYPEVAR;
    }

    private static Type withoutOptional(Type type) {
        return type.isOptionalType() ? type.getOptionalBaseType() : type;
    }

    private static boolean isBean(Type type, MappingBuilderContext ctx) {
        return !type.isEnumType() && !type.isJavaLangType() && !type.isIterableOrStreamType() && !type.isMapType()
            && ctx.canGenerateAutoSubMappingFor( type );
    }

    /**
     * @return the name of each property of the beans, and of each other source parameter
     */
    Set<String> getImplicitKeys() {
        return getImplicitSources().stream().map( BeanToMapEntries::getKey ).collect( Collectors.toSet() );
    }

    /**
     * @return the entries of the map when the defined mappings are taken into account
     */
    Map<String, Accessor> getEntries(MappingReferences mappingReferences, BeanMappingOptions beanMapping) {
        List<MappingReference> validReferences = mappingReferences.getMappingReferences().stream()
            .filter( MappingReference::isValid )
            .collect( Collectors.toList() );

        if ( beanMapping == null || !beanMapping.isIgnoredByDefault() ) {
            unusedSources.addAll( getImplicitSources() );
            validReferences.forEach( this::addSourcesOfTargetThis );
            validReferences.forEach( this::removeUsedSources );
            if ( beanMapping != null ) {
                List<String> ignoredProperties = beanMapping.getIgnoreUnmappedSourceProperties();
                unusedSources.removeIf( source ->
                    source.size() == 2 && ignoredProperties.contains( getKey( source ) ) );
            }
        }
        // An unknown key that is ignored is most likely a typo, it is reported as an unknown property.
        Stream<String> definedKeys = validReferences.stream()
            .filter( reference -> !reference.getMapping().isIgnored() )
            .map( reference -> reference.getTargetReference().getShallowestPropertyName() )
            .filter( Objects::nonNull );
        Map<String, Accessor> entries = new LinkedHashMap<>();
        Stream.concat( unusedSources.stream().map( BeanToMapEntries::getKey ), definedKeys )
            .forEach( key -> entries.computeIfAbsent( key, mapType::getMapEntryWriteAccessor ) );
        return entries;
    }

    ReadAccessor getReadAccessor(String key) {
        return mapType.getReadAccessor( key, true );
    }

    /**
     * @return whether the property still has to be added to the map, i.e. it is not used in a defined mapping
     */
    boolean isUnused(Parameter bean, String property) {
        return unusedSources.contains( Arrays.asList( bean.getName(), property ) );
    }

    /**
     * @return whether an error was reported, because a mapping has a nested target
     */
    boolean reportNestedTargets(MappingReferences mappingReferences) {
        boolean hasNestedTargets = false;
        for ( MappingReference reference : mappingReferences.getMappingReferences() ) {
            if ( reference.isValid() && reference.getTargetReference().isNested() ) {
                MappingOptions mapping = reference.getMapping();
                ctx.getMessager().printMessage(
                    mapping.getElement(),
                    mapping.getMirror(),
                    mapping.getTargetAnnotationValue(),
                    Message.BEANMAPPING_NESTED_TARGET_IN_MAP,
                    mapping.getTargetName(),
                    mapType.describe()
                );
                hasNestedTargets = true;
            }
        }
        return hasNestedTargets;
    }

    void reportParametersNamedLikeProperty(Set<String> keys) {
        for ( List<String> source : unusedSources ) {
            String key = getKey( source );
            if ( source.size() == 1 && keys.contains( key )
                && beans.stream().anyMatch( bean -> isUnused( bean, key ) ) ) {
                ctx.getMessager().printMessage(
                    method.getExecutable(),
                    Message.BEANMAPPING_SEVERAL_POSSIBLE_SOURCES,
                    key
                );
            }
        }
    }

    private List<List<String>> getImplicitSources() {
        List<List<String>> sources = new ArrayList<>();
        for ( Parameter parameter : method.getSourceParameters() ) {
            List<String> parameterPath = Collections.singletonList( parameter.getName() );
            if ( beans.contains( parameter ) ) {
                addProperties( sources, parameterPath, withoutOptional( parameter.getType() ) );
            }
            else {
                sources.add( parameterPath );
            }
        }
        return sources;
    }

    private void addSourcesOfTargetThis(MappingReference reference) {
        if ( reference.getTargetReference().getShallowestPropertyName() == null ) {
            SourceReference source = reference.getSourceReference();
            if ( source.getDeepestProperty() != null ) {
                addProperties( unusedSources, source.getElementNames(), source.getDeepestProperty().getType() );
            }
        }
    }

    private void removeUsedSources(MappingReference reference) {
        if ( reference.getSourceReference() != null ) {
            List<String> used = reference.getSourceReference().getElementNames();
            unusedSources.removeIf( source ->
                source.size() <= used.size() && source.equals( used.subList( 0, source.size() ) ) );
        }
    }

    private static void addProperties(Collection<List<String>> sources, List<String> path, Type bean) {
        for ( String property : bean.getPropertyReadAccessors().keySet() ) {
            List<String> source = new ArrayList<>( path );
            source.add( property );
            sources.add( source );
        }
    }

    private static String getKey(List<String> source) {
        return source.get( source.size() - 1 );
    }
}
