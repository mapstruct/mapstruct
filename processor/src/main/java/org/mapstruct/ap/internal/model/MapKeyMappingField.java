/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.element.VariableElement;

import org.mapstruct.ap.internal.gem.MapKeyMappingGem;
import org.mapstruct.ap.internal.gem.MapKeyMappingsGem;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.model.source.Method;
import org.mapstruct.ap.internal.util.Message;
import org.mapstruct.ap.internal.util.Strings;

/**
 * The field holding explicit key mappings for one map mapping method.
 */
public class MapKeyMappingField extends Field {

    private final MapKeyMappingConstructorFragment initializer;

    private MapKeyMappingField(Type type, String name, List<MapKeyMappingConstructorFragment.KeyMapping> entries) {
        super( type, name, true );
        this.initializer = new MapKeyMappingConstructorFragment( name, type, entries );
    }

    public static MapKeyMappingField create(MappingBuilderContext ctx, Method method,
                                            Type sourceType, Type targetType) {
        // A forged mapping is not the method on which explicit keys were configured.
        if ( method instanceof ForgedMethod ) {
            return null;
        }
        MapKeyMappingGem single = MapKeyMappingGem.instanceOn( method.getExecutable() );
        MapKeyMappingsGem multiple = MapKeyMappingsGem.instanceOn( method.getExecutable() );
        List<MapKeyMappingGem> mappings = new ArrayList<>();
        if ( single != null ) {
            mappings.add( single );
        }
        if ( multiple != null ) {
            mappings.addAll( multiple.value().get() );
        }
        if ( mappings.isEmpty() ) {
            return null;
        }

        Set<String> seen = new HashSet<>();
        List<MapKeyMappingConstructorFragment.KeyMapping> entries = new ArrayList<>();
        for ( MapKeyMappingGem mapping : mappings ) {
            String source = constantExpression( sourceType, mapping.source().get() );
            String target = constantExpression( targetType, mapping.target().get() );
            if ( source == null ) {
                ctx.getMessager().printMessage( method.getExecutable(), mapping.mirror(),
                    mapping.source().getAnnotationValue(), Message.MAPKEYMAPPING_INVALID_KEY,
                    mapping.source().get(), sourceType );
            }
            else if ( !seen.add( source ) ) {
                ctx.getMessager().printMessage( method.getExecutable(), mapping.mirror(),
                    mapping.source().getAnnotationValue(), Message.MAPKEYMAPPING_DUPLICATE_SOURCE,
                    mapping.source().get() );
            }
            if ( target == null ) {
                ctx.getMessager().printMessage( method.getExecutable(), mapping.mirror(),
                    mapping.target().getAnnotationValue(), Message.MAPKEYMAPPING_INVALID_KEY,
                    mapping.target().get(), targetType );
            }
            if ( source != null && target != null ) {
                entries.add( new MapKeyMappingConstructorFragment.KeyMapping( source, target ) );
            }
        }
        if ( entries.isEmpty() ) {
            return null;
        }

        Type fieldType = ctx.getTypeFactory().getType( ctx.getTypeUtils().getDeclaredType(
            ctx.getElementUtils().getTypeElement( Map.class.getCanonicalName() ),
            sourceType.getTypeMirror(), targetType.getTypeMirror() ) );
        List<String> names = Field.getFieldNames( ctx.getUsedSupportedFields() );
        for ( MapperReference reference : ctx.getMapperReferences() ) {
            names.add( reference.getVariableName() );
        }
        for ( VariableElement existing : ctx.getElementUtils().getAllEnclosedFields( ctx.getMapperTypeElement() ) ) {
            names.add( existing.getSimpleName().toString() );
        }
        String name = Strings.getSafeVariableName( method.getName() + "KeyMappings", names );
        MapKeyMappingField field = new MapKeyMappingField( fieldType, name, entries );
        ctx.getUsedSupportedFields().add( field );
        ctx.getConstructorFragments().add( field.initializer );
        return field;
    }

    private static String constantExpression(Type type, String value) {
        if ( type.isEnumType() ) {
            return type.getEnumConstants().contains( value ) ? type.getFullyQualifiedName() + "." + value : null;
        }
        try {
            switch ( type.getFullyQualifiedName() ) {
                case "java.lang.String":
                    return "\"" + escapeJava( value ) + "\"";
                case "java.lang.Byte":
                    return "(byte) " + Byte.valueOf( value );
                case "java.lang.Short":
                    return "(short) " + Short.valueOf( value );
                case "java.lang.Integer":
                    return Integer.valueOf( value ).toString();
                case "java.lang.Long":
                    return Long.valueOf( value.endsWith( "L" ) || value.endsWith( "l" )
                        ? value.substring( 0, value.length() - 1 ) : value ) + "L";
                case "java.lang.Float":
                    float floatValue = Float.parseFloat( value );
                    return Float.isFinite( floatValue ) ? Float.toString( floatValue ) + "F" : null;
                case "java.lang.Double":
                    double doubleValue = Double.parseDouble( value );
                    return Double.isFinite( doubleValue ) ? Double.toString( doubleValue ) + "D" : null;
                case "java.lang.Boolean":
                    return "true".equals( value ) || "false".equals( value ) ? value : null;
                case "java.lang.Character":
                    return value.length() == 1 ? "'" + escapeJava( value ) + "'" : null;
                default:
                    return null;
            }
        }
        catch ( NumberFormatException ex ) {
            return null;
        }
    }

    private static String escapeJava(String value) {
        StringBuilder result = new StringBuilder( value.length() );
        for ( int i = 0; i < value.length(); i++ ) {
            char c = value.charAt( i );
            switch ( c ) {
                case '\\':
                    result.append( "\\\\" );
                    break;
                case '"':
                    result.append( "\\\"" );
                    break;
                case '\'':
                    result.append( "\\'" );
                    break;
                case '\r':
                    result.append( "\\r" );
                    break;
                case '\n':
                    result.append( "\\n" );
                    break;
                case '\t':
                    result.append( "\\t" );
                    break;
                case '\b':
                    result.append( "\\b" );
                    break;
                case '\f':
                    result.append( "\\f" );
                    break;
                default:
                    if ( Character.isISOControl( c ) ) {
                        result.append( '\\' ).append( Integer.toOctalString( c + 512 ).substring( 1 ) );
                    }
                    else {
                        result.append( c );
                    }
            }
        }
        return result.toString();
    }

    @Override
    public Set<Type> getImportTypes() {
        Set<Type> types = new HashSet<>( Collections.singleton( getType() ) );
        types.addAll( initializer.getImportTypes() );
        return types;
    }

    @Override
    protected String getTemplateName() {
        return getTemplateNameForClass( Field.class );
    }
}
