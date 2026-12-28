/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.source;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.mapstruct.ap.internal.gem.MapperConfigGem;
import org.mapstruct.ap.internal.gem.MapperGem;
import org.mapstruct.ap.internal.util.FormattingMessager;
import org.mapstruct.ap.internal.util.Message;
import org.mapstruct.ap.spi.TypeHierarchyErroneousException;
import org.mapstruct.tools.gem.GemValue;

/**
 * The configurations explicitly referenced by a mapper, from the nearest configuration to the root.
 */
final class MapperConfigChain {

    private final List<Configuration> configurations;

    private MapperConfigChain(List<Configuration> configurations) {
        this.configurations = configurations;
    }

    static MapperConfigChain resolve(TypeElement mapperElement, MapperGem mapper, FormattingMessager messager) {
        List<Configuration> configurations = new ArrayList<>();
        Map<TypeElement, Integer> visited = new HashMap<>();

        TypeElement owner = mapperElement;
        AnnotationMirror mirror = mapper.mirror();
        GemValue<TypeMirror> config = mapper.config();

        while ( config != null && config.getAnnotationValue() != null ) {
            TypeMirror type = config.getValue();
            if ( type == null || type.getKind() == TypeKind.ERROR ) {
                // Use the owner for the final diagnostic if the type is never generated.
                throw new TypeHierarchyErroneousException( owner );
            }
            if ( type.getKind() == TypeKind.VOID ) {
                break;
            }
            if ( type.getKind() != TypeKind.DECLARED ) {
                if ( configurations.isEmpty() ) {
                    // Preserve the existing behavior for non-declared types referenced directly by @Mapper.
                    break;
                }
                reportInvalidType( messager, owner, mirror, config, type.toString(), mapperElement );
                return null;
            }

            DeclaredType configType = (DeclaredType) type;
            TypeElement configElement = (TypeElement) configType.asElement();
            Integer firstOccurrence = visited.putIfAbsent( configElement, configurations.size() );
            if ( firstOccurrence != null ) {
                messager.printMessage(
                    owner,
                    mirror,
                    config.getAnnotationValue(),
                    Message.MAPPER_CONFIG_CYCLE,
                    mapperElement.getQualifiedName(),
                    cyclePath( configurations, firstOccurrence, configElement )
                );
                return null;
            }

            MapperConfigGem parent = MapperConfigGem.instanceOn( configElement );
            if ( parent == null ) {
                reportInvalidType(
                    messager,
                    owner,
                    mirror,
                    config,
                    configElement.getQualifiedName().toString(),
                    mapperElement
                );
                return null;
            }

            configurations.add( new Configuration( configType, parent ) );
            owner = configElement;
            mirror = parent.mirror();
            config = parent.config();
        }

        return new MapperConfigChain( configurations );
    }

    private static void reportInvalidType(FormattingMessager messager, TypeElement owner, AnnotationMirror mirror,
                                          GemValue<TypeMirror> config, String type, TypeElement mapperElement) {
        messager.printMessage(
            owner,
            mirror,
            config.getAnnotationValue(),
            Message.MAPPER_CONFIG_INVALID_TYPE,
            type,
            owner.getQualifiedName(),
            mapperElement.getQualifiedName()
        );
    }

    private static String cyclePath(List<Configuration> configurations, int firstOccurrence, TypeElement repeated) {
        List<String> names = new ArrayList<>();
        for ( int i = firstOccurrence; i < configurations.size(); i++ ) {
            TypeElement element = (TypeElement) configurations.get( i ).type.asElement();
            names.add( element.getQualifiedName().toString() );
        }
        names.add( repeated.getQualifiedName().toString() );
        return String.join( " -> ", names );
    }

    List<DeclaredType> types() {
        List<DeclaredType> result = new ArrayList<>( configurations.size() );
        for ( Configuration configuration : configurations ) {
            result.add( configuration.type );
        }
        return Collections.unmodifiableList( result );
    }

    DelegatingOptions wrap(DelegatingOptions defaults) {
        DelegatingOptions result = defaults;
        for ( int i = configurations.size() - 1; i >= 0; i-- ) {
            result = new MapperConfigOptions( configurations.get( i ).gem, result );
        }
        return result;
    }

    private static final class Configuration {
        private final DeclaredType type;
        private final MapperConfigGem gem;

        private Configuration(DeclaredType type, MapperConfigGem gem) {
            this.type = type;
            this.gem = gem;
        }
    }

}
