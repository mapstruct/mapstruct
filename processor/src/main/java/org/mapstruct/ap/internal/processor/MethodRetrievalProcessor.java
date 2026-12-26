/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.processor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.ExecutableType;
import javax.lang.model.type.TypeKind;

import org.mapstruct.ap.internal.gem.BeanMappingGem;
import org.mapstruct.ap.internal.gem.ConditionGem;
import org.mapstruct.ap.internal.gem.IgnoredGem;
import org.mapstruct.ap.internal.gem.IgnoredListGem;
import org.mapstruct.ap.internal.gem.IterableMappingGem;
import org.mapstruct.ap.internal.gem.MapMappingGem;
import org.mapstruct.ap.internal.gem.MappingGem;
import org.mapstruct.ap.internal.gem.MappingsGem;
import org.mapstruct.ap.internal.gem.ObjectFactoryGem;
import org.mapstruct.ap.internal.gem.SourcePropertyNameGem;
import org.mapstruct.ap.internal.gem.SubclassMappingGem;
import org.mapstruct.ap.internal.gem.SubclassMappingsGem;
import org.mapstruct.ap.internal.gem.TargetPropertyNameGem;
import org.mapstruct.ap.internal.gem.ValueMappingGem;
import org.mapstruct.ap.internal.gem.ValueMappingsGem;
import org.mapstruct.ap.internal.model.common.Parameter;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.model.common.TypeFactory;
import org.mapstruct.ap.internal.model.source.BeanMappingOptions;
import org.mapstruct.ap.internal.model.source.ConditionOptions;
import org.mapstruct.ap.internal.model.source.EnumMappingOptions;
import org.mapstruct.ap.internal.model.source.InheritanceCandidate;
import org.mapstruct.ap.internal.model.source.IterableMappingOptions;
import org.mapstruct.ap.internal.model.source.MapMappingOptions;
import org.mapstruct.ap.internal.model.source.MapperOptions;
import org.mapstruct.ap.internal.model.source.MappingOptions;
import org.mapstruct.ap.internal.model.source.ParameterProvidedMethods;
import org.mapstruct.ap.internal.model.source.SourceMethod;
import org.mapstruct.ap.internal.model.source.SubclassMappingOptions;
import org.mapstruct.ap.internal.model.source.SubclassValidator;
import org.mapstruct.ap.internal.model.source.ValueMappingOptions;
import org.mapstruct.ap.internal.option.Options;
import org.mapstruct.ap.internal.processor.PrototypeMethodCollector.PrototypeMethod;
import org.mapstruct.ap.internal.util.AccessorNamingUtils;
import org.mapstruct.ap.internal.util.AnnotationProcessingException;
import org.mapstruct.ap.internal.util.ElementUtils;
import org.mapstruct.ap.internal.util.Executables;
import org.mapstruct.ap.internal.util.FormattingMessager;
import org.mapstruct.ap.internal.util.Message;
import org.mapstruct.ap.internal.util.MetaAnnotations;
import org.mapstruct.ap.internal.util.RepeatableAnnotations;
import org.mapstruct.ap.internal.util.TypeUtils;
import org.mapstruct.ap.internal.util.accessor.NullabilityResolver;
import org.mapstruct.ap.spi.EnumTransformationStrategy;

/**
 * A {@link ModelElementProcessor} which retrieves a list of {@link SourceMethod}s
 * representing all the mapping methods of the given bean mapper type as well as
 * all referenced mapper methods declared by other mappers referenced by the
 * current mapper.
 *
 * @author Gunnar Morling
 */
public class MethodRetrievalProcessor implements ModelElementProcessor<Void, List<SourceMethod>> {

    private static final String MAPPING_FQN = "org.mapstruct.Mapping";
    private static final String MAPPINGS_FQN = "org.mapstruct.Mappings";
    private static final String SUB_CLASS_MAPPING_FQN = "org.mapstruct.SubclassMapping";
    private static final String SUB_CLASS_MAPPINGS_FQN = "org.mapstruct.SubclassMappings";
    private static final String VALUE_MAPPING_FQN = "org.mapstruct.ValueMapping";
    private static final String VALUE_MAPPINGS_FQN = "org.mapstruct.ValueMappings";
    private static final String CONDITION_FQN = "org.mapstruct.Condition";
    private static final String IGNORED_FQN = "org.mapstruct.Ignored";
    private static final String IGNORED_LIST_FQN = "org.mapstruct.IgnoredList";
    private FormattingMessager messager;
    private TypeFactory typeFactory;
    private AccessorNamingUtils accessorNaming;
    private Map<String, EnumTransformationStrategy> enumTransformationStrategies;
    private TypeUtils typeUtils;
    private ElementUtils elementUtils;
    private Options options;
    private NullabilityResolver nullabilityResolver;

    @Override
    public List<SourceMethod> process(ProcessorContext context, TypeElement mapperTypeElement, Void sourceModel) {
        this.messager = context.getMessager();
        this.typeFactory = context.getTypeFactory();
        this.accessorNaming = context.getAccessorNaming();
        this.typeUtils = context.getTypeUtils();
        this.elementUtils = context.getElementUtils();
        this.enumTransformationStrategies = context.getEnumTransformationStrategies();
        this.options = context.getOptions();
        this.nullabilityResolver = context.getNullabilityResolver();

        this.messager.note( 0, Message.PROCESSING_NOTE, mapperTypeElement );

        MapperOptions mapperOptions = context.getMapperOptions();

        for ( DeclaredType mapperConfig : mapperOptions.mapperConfigTypes() ) {
            this.messager.note( 0, Message.CONFIG_NOTE, mapperConfig.asElement().getSimpleName() );
        }

        if ( !mapperOptions.isValid() ) {
            throw new AnnotationProcessingException(
                "Couldn't retrieve @Mapper annotation",
                mapperTypeElement,
                mapperOptions.getAnnotationMirror() );
        }

        List<InheritanceCandidate> prototypeMethods = retrievePrototypeMethods( mapperTypeElement, mapperOptions );
        return retrieveMethods(
            typeFactory.getType( mapperTypeElement.asType() ),
            mapperTypeElement,
            mapperOptions,
            prototypeMethods
        );
    }

    @Override
    public int getPriority() {
        return 1;
    }

    private List<InheritanceCandidate> retrievePrototypeMethods(TypeElement mapperTypeElement,
            MapperOptions mapperAnnotation) {
        if ( mapperAnnotation.mapperConfigTypes().isEmpty() ) {
            return Collections.emptyList();
        }

        PrototypeMethodCollector collector = new PrototypeMethodCollector( elementUtils, typeUtils );
        List<PrototypeMethod> prototypes = collector.collect( mapperAnnotation.mapperConfigTypes() );
        Map<ExecutableElement, DeclaredMappingOptions> declarations = new HashMap<>();
        List<InheritanceCandidate> methods = new ArrayList<>( prototypes.size() );
        for ( PrototypeMethod prototype : prototypes ) {
            ExecutableElement executable = prototype.getExecutable();
            ExecutableType methodType = typeFactory.getMethodType( prototype.getConfigType(), executable );
            List<Parameter> parameters = typeFactory.getParameters( methodType, executable );
            Type returnType = typeFactory.getReturnType( methodType );
            Function<FormattingMessager, SourceMethod> methodFactory = signatureMessager ->
                getMethodRequiringImplementation( methodType, executable, parameters, returnType, mapperAnnotation,
                    Collections.emptyList(), mapperTypeElement, signatureMessager, declarations );

            if ( !prototype.getSpecializations().isEmpty() ) {
                // Erasure can invalidate a signature or its @Context methods even when a specialization is valid.
                methods.add( InheritanceCandidate.forRawPrototype(
                    executable, parameters, returnType, prototype.getSpecializations(), methodFactory
                ) );
            }
            else {
                SourceMethod method = methodFactory.apply( messager );
                if ( method != null ) {
                    methods.add( InheritanceCandidate.forMethod( method ) );
                }
            }
        }

        return methods;
    }

    /**
     * Retrieves the mapping methods declared by the given mapper type.
     *
     * @param usedMapperType The type of interest (either the mapper to implement, a used mapper via @uses annotation,
     *                   or a parameter type annotated with @Context)
     * @param mapperToImplement the top level type (mapper) that requires implementation
     * @param mapperOptions the mapper config
     * @param prototypeMethods prototype methods defined in mapper config type
     * @return All mapping methods declared by the given type
     */
    private List<SourceMethod> retrieveMethods(Type usedMapperType, TypeElement mapperToImplement,
                                               MapperOptions mapperOptions,
                                               List<InheritanceCandidate> prototypeMethods) {
        List<SourceMethod> methods = new ArrayList<>();

        TypeElement usedMapper = usedMapperType.getTypeElement();
        for ( ExecutableElement executable : elementUtils.getAllEnclosedExecutableElements( usedMapper ) ) {
            SourceMethod method = getMethod(
                usedMapperType,
                executable,
                mapperToImplement,
                mapperOptions,
                prototypeMethods );

            if ( method != null ) {
                methods.add( method );
            }
        }

        //Add all methods of used mappers in order to reference them in the aggregated model
        if ( usedMapper.equals( mapperToImplement ) ) {
            for ( DeclaredType mapper : mapperOptions.uses() ) {
                TypeElement usesMapperElement = asTypeElement( mapper );
                if ( !mapperToImplement.equals( usesMapperElement ) ) {
                    methods.addAll( retrieveMethods(
                        typeFactory.getType( mapper ),
                        mapperToImplement,
                        mapperOptions,
                        prototypeMethods ) );
                }
                else {
                    messager.printMessage(
                        mapperToImplement,
                        mapperOptions.getAnnotationMirror(),
                        Message.RETRIEVAL_MAPPER_USES_CYCLE,
                        mapperToImplement
                    );
                }
            }
        }

        return methods;
    }

    private TypeElement asTypeElement(DeclaredType type) {
        return (TypeElement) type.asElement();
    }

    private SourceMethod getMethod(Type usedMapperType,
                                   ExecutableElement method,
                                   TypeElement mapperToImplement,
                                   MapperOptions mapperOptions,
                                   List<InheritanceCandidate> prototypeMethods) {
        TypeElement usedMapper = usedMapperType.getTypeElement();
        ExecutableType methodType = typeFactory.getMethodType( (DeclaredType) usedMapperType.getTypeMirror(), method );
        List<Parameter> parameters = typeFactory.getParameters( methodType, method );
        Type returnType = typeFactory.getReturnType( methodType );

        boolean methodRequiresImplementation = method.getModifiers().contains( Modifier.ABSTRACT );

        //add method with property mappings if an implementation needs to be generated
        if ( ( usedMapper.equals( mapperToImplement ) ) && methodRequiresImplementation ) {
            return getMethodRequiringImplementation( methodType,
                method,
                parameters,
                returnType,
                mapperOptions,
                prototypeMethods,
                mapperToImplement,
                messager,
                null );
        }
        // otherwise add reference to existing mapper method
        else if ( isValidReferencedMethod( parameters ) || isValidFactoryMethod( method, parameters, returnType )
            || isValidLifecycleCallbackMethod( method )
            || isValidPresenceCheckMethod( method, parameters, returnType ) ) {
            return getReferencedMethod( usedMapper, methodType, method, mapperToImplement, parameters );
        }
        else {
            return null;
        }
    }

    private SourceMethod getMethodRequiringImplementation(ExecutableType methodType, ExecutableElement method,
            List<Parameter> parameters,
            Type returnType,
            MapperOptions mapperOptions,
            List<InheritanceCandidate> prototypeMethods,
            TypeElement mapperToImplement,
            FormattingMessager signatureMessager,
            Map<ExecutableElement, DeclaredMappingOptions> prototypeDeclarations) {
        List<Parameter> sourceParameters = Parameter.getSourceParameters( parameters );
        List<Parameter> contextParameters = Parameter.getContextParameters( parameters );
        Parameter targetParameter = extractTargetParameter( parameters );
        Type resultType = selectResultType( returnType, targetParameter );

        Message signatureError = checkParameterAndReturnType(
            method,
            sourceParameters,
            targetParameter,
            contextParameters,
            resultType,
            returnType,
            SourceMethod.containsTargetTypeParameter( parameters )
        );

        if ( signatureError != null ) {
            signatureMessager.printMessage( method, signatureError );
            return null;
        }

        ParameterProvidedMethods contextProvidedMethods =
            retrieveContextProvidedMethods( contextParameters, mapperToImplement, mapperOptions );

        DeclaredMappingOptions declared;
        Set<MappingOptions> mappings;
        if ( prototypeDeclarations == null ) {
            declared = new DeclaredMappingOptions( method, mapperOptions );
            mappings = declared.mappings;
        }
        else {
            // Different signatures of one prototype share annotations, but inheritance modifies each mapping set.
            declared = prototypeDeclarations.computeIfAbsent(
                method, m -> new DeclaredMappingOptions( m, mapperOptions )
            );
            mappings = new LinkedHashSet<>( declared.mappings );
        }

        // We want to get as much error reporting as possible.
        // If targetParameter is not null it means we have an update method
        SubclassValidator subclassValidator = new SubclassValidator( messager, typeUtils );
        Set<SubclassMappingOptions> subclassMappingOptions = getSubclassMappings(
            sourceParameters,
            targetParameter != null ? null : resultType,
            method,
            declared.beanMapping,
            subclassValidator
        );

        return new SourceMethod.Builder()
            .setExecutable( method )
            .setParameters( parameters )
            .setReturnType( returnType )
            .setExceptionTypes( typeFactory.getThrownTypes( methodType ) )
            .setMapper( mapperOptions )
            .setBeanMappingOptions( declared.beanMapping )
            .setMappingOptions( mappings )
            .setIterableMappingOptions( declared.iterableMapping )
            .setMapMappingOptions( declared.mapMapping )
            .setValueMappingOptionss( new ArrayList<>( declared.valueMappings ) )
            .setEnumMappingOptions( declared.enumMapping )
            .setSubclassMappings( subclassMappingOptions )
            .setSubclassValidator( subclassValidator )
            .setTypeUtils( typeUtils )
            .setTypeFactory( typeFactory )
            .setPrototypeMethods( prototypeMethods )
            .setContextProvidedMethods( contextProvidedMethods )
            .setVerboseLogging( options.isVerbose() )
            .setNullability( nullabilityResolver.getMethodReturnTypeNullability( method ) )
            .build();
    }

    private ParameterProvidedMethods retrieveContextProvidedMethods(
            List<Parameter> contextParameters, TypeElement mapperToImplement, MapperOptions mapperConfig) {

        ParameterProvidedMethods.Builder builder = ParameterProvidedMethods.builder();
        for ( Parameter contextParam : contextParameters ) {
            if ( contextParam.getType().isPrimitive() || contextParam.getType().isArrayType() ) {
                continue;
            }
            List<SourceMethod> contextParamMethods = retrieveMethods(
                contextParam.getType(),
                mapperToImplement,
                mapperConfig,
                Collections.emptyList() );

            List<SourceMethod> contextProvidedMethods = new ArrayList<>( contextParamMethods.size() );
            for ( SourceMethod sourceMethod : contextParamMethods ) {
                if ( sourceMethod.isLifecycleCallbackMethod() || sourceMethod.isObjectFactory()
                    || sourceMethod.getConditionOptions().isAnyStrategyApplicable() ) {
                    contextProvidedMethods.add( sourceMethod );
                }
            }

            builder.addMethodsForParameter( contextParam, contextProvidedMethods );
        }

        return builder.build();
    }

    private SourceMethod getReferencedMethod(TypeElement usedMapper, ExecutableType methodType,
                                             ExecutableElement method, TypeElement mapperToImplement,
                                             List<Parameter> parameters) {
        Type returnType = typeFactory.getReturnType( methodType );
        List<Type> exceptionTypes = typeFactory.getThrownTypes( methodType );
        Type usedMapperAsType = typeFactory.getType( usedMapper );
        Type mapperToImplementAsType = typeFactory.getType( mapperToImplement );

        if ( !mapperToImplementAsType.canAccess( usedMapperAsType, method ) ) {
            return null;
        }


        Type definingType = typeFactory.getType( method.getEnclosingElement().asType() );

        return new SourceMethod.Builder()
            .setDeclaringMapper( usedMapper.equals( mapperToImplement ) ? null : usedMapperAsType )
            .setDefiningType( definingType )
            .setExecutable( method )
            .setParameters( parameters )
            .setReturnType( returnType )
            .setExceptionTypes( exceptionTypes )
            .setTypeUtils( typeUtils )
            .setTypeFactory( typeFactory )
            .setConditionOptions( getConditionOptions( method, parameters ) )
            .setVerboseLogging( options.isVerbose() )
            .setNullability( nullabilityResolver.getMethodReturnTypeNullability( method ) )
            .build();
    }

    private boolean isValidLifecycleCallbackMethod(ExecutableElement method) {
        return Executables.isLifecycleCallbackMethod( method );
    }

    private boolean isValidReferencedMethod(List<Parameter> parameters) {
        return isValidReferencedOrFactoryMethod( 1, 1, parameters );
    }

    private boolean isValidFactoryMethod(ExecutableElement method, List<Parameter> parameters, Type returnType) {
        return !isVoid( returnType )
            && ( isValidReferencedOrFactoryMethod( 0, 0, parameters ) || hasFactoryAnnotation( method ) );
    }

    private boolean hasFactoryAnnotation(ExecutableElement method) {
        return ObjectFactoryGem.instanceOn( method ) != null;
    }

    private boolean isValidPresenceCheckMethod(ExecutableElement method, List<Parameter> parameters, Type returnType) {
        for ( Parameter param : parameters ) {

            if ( param.isSourcePropertyName() && !param.getType().isString() ) {
                messager.printMessage(
                    param.getElement(),
                    SourcePropertyNameGem.instanceOn( param.getElement() ).mirror(),
                    Message.RETRIEVAL_SOURCE_PROPERTY_NAME_WRONG_TYPE
                );
                return false;
            }

            if ( param.isTargetPropertyName() && !param.getType().isString() ) {
                messager.printMessage(
                    param.getElement(),
                    TargetPropertyNameGem.instanceOn( param.getElement() ).mirror(),
                    Message.RETRIEVAL_TARGET_PROPERTY_NAME_WRONG_TYPE
                );
                return false;
            }
        }
        return isBoolean( returnType ) && hasConditionAnnotation( method );
    }

    private boolean hasConditionAnnotation(ExecutableElement method) {
        return ConditionGem.instanceOn( method ) != null;
    }

    private boolean isVoid(Type returnType) {
        return returnType.getTypeMirror().getKind() == TypeKind.VOID;
    }

    private boolean isBoolean(Type returnType) {
        return Boolean.class.getCanonicalName().equals( returnType.getBoxedEquivalent().getFullyQualifiedName() );
    }

    private boolean isValidReferencedOrFactoryMethod(int sourceParamCount, int targetParamCount,
                                                     List<Parameter> parameters) {
        int validSourceParameters = 0;
        int targetParameters = 0;
        int targetTypeParameters = 0;

        for ( Parameter param : parameters ) {
            if ( param.isMappingTarget() ) {
                targetParameters++;
            }
            else if ( param.isTargetType() ) {
                targetTypeParameters++;
            }
            else if ( !param.isMappingContext() ) {
                validSourceParameters++;
            }
        }

        return validSourceParameters == sourceParamCount
            && targetParameters <= targetParamCount
            && targetTypeParameters <= 1;
    }

    private Parameter extractTargetParameter(List<Parameter> parameters) {
        for ( Parameter param : parameters ) {
            if ( param.isMappingTarget() ) {
                return param;
            }
        }

        return null;
    }

    private Type selectResultType(Type returnType, Parameter targetParameter) {
        if ( null != targetParameter ) {
            return targetParameter.getType();
        }
        else {
            return returnType;
        }
    }

    private Message checkParameterAndReturnType(ExecutableElement method, List<Parameter> sourceParameters,
                                                Parameter targetParameter, List<Parameter> contextParameters,
                                                Type resultType, Type returnType, boolean containsTargetTypeParameter) {
        if ( sourceParameters.isEmpty() ) {
            return Message.RETRIEVAL_NO_INPUT_ARGS;
        }

        if ( targetParameter != null
            && ( sourceParameters.size() + contextParameters.size() + 1 != method.getParameters().size() ) ) {
            return Message.RETRIEVAL_DUPLICATE_MAPPING_TARGETS;
        }

        if ( isVoid( resultType ) ) {
            return Message.RETRIEVAL_VOID_MAPPING_METHOD;
        }

        if ( returnType.getTypeMirror().getKind() != TypeKind.VOID &&
                        !resultType.isAssignableTo( returnType ) &&
                        !resultType.isAssignableTo( typeFactory.effectiveResultTypeFor( returnType, null ) ) ) {
            return Message.RETRIEVAL_NON_ASSIGNABLE_RESULTTYPE;
        }

        for ( Parameter sourceParameter : sourceParameters ) {
            if ( sourceParameter.getType().isTypeVar() ) {
                return Message.RETRIEVAL_TYPE_VAR_SOURCE;
            }
        }

        Set<Type> contextParameterTypes = new HashSet<>();
        for ( Parameter contextParameter : contextParameters ) {
            if ( !contextParameterTypes.add( contextParameter.getType() ) ) {
                return Message.RETRIEVAL_CONTEXT_PARAMS_WITH_SAME_TYPE;
            }
        }

        if ( returnType.isTypeVar() || resultType.isTypeVar() ) {
            return Message.RETRIEVAL_TYPE_VAR_RESULT;
        }

        if ( sourceParameters.size() == 1 ) {
            Type parameterType = sourceParameters.get( 0 ).getType();

            if ( !parameterType.isIterableOrStreamType() && resultType.isStreamOrIterableFromJavaStdLib() ) {
                return Message.RETRIEVAL_NON_ITERABLE_TO_ITERABLE;
            }

            if ( !parameterType.isIterableOrStreamType() && resultType.isArrayType() ) {
                return Message.RETRIEVAL_NON_ITERABLE_TO_ARRAY;
            }

            if ( parameterType.isPrimitive() ) {
                return Message.RETRIEVAL_PRIMITIVE_PARAMETER;
            }

            for ( Type typeParameter : parameterType.getTypeParameters() ) {
                if ( typeParameter.hasSuperBound() ) {
                    return Message.RETRIEVAL_WILDCARD_SUPER_BOUND_SOURCE;
                }

                if ( typeParameter.isTypeVar() ) {
                    return Message.RETRIEVAL_TYPE_VAR_SOURCE;
                }
            }
        }

        if ( containsTargetTypeParameter ) {
            return Message.RETRIEVAL_MAPPING_HAS_TARGET_TYPE_PARAMETER;
        }

        if ( resultType.isPrimitive() ) {
            return Message.RETRIEVAL_PRIMITIVE_RETURN;
        }

        for ( Type typeParameter : resultType.getTypeParameters() ) {
            if ( typeParameter.isTypeVar() ) {
                return Message.RETRIEVAL_TYPE_VAR_RESULT;
            }
            if ( typeParameter.hasExtendsBound() ) {
                return Message.RETRIEVAL_WILDCARD_EXTENDS_BOUND_RESULT;
            }
        }

        if ( Executables.isAfterMappingMethod( method ) ) {
            return Message.RETRIEVAL_AFTER_METHOD_NOT_IMPLEMENTED;
        }

        if ( Executables.isBeforeMappingMethod( method ) ) {
            return Message.RETRIEVAL_BEFORE_METHOD_NOT_IMPLEMENTED;
        }

        return null;
    }

    /**
     * Retrieves the mappings configured via {@code @Mapping} from the given method.
     *
     * @param method The method of interest
     * @param beanMapping options coming from bean mapping method
     * @return The mappings for the given method, keyed by target property name
     */
    private Set<MappingOptions> getMappings(ExecutableElement method, BeanMappingOptions beanMapping) {
        Set<MappingOptions> processedAnnotations = new RepeatableMappings( beanMapping )
                .getProcessedAnnotations( method );
        processedAnnotations.addAll( new IgnoredConditions( processedAnnotations )
                .getProcessedAnnotations( method ) );
        return processedAnnotations;
    }

    /**
     * Retrieves the subclass mappings configured via {@code @SubclassMapping} from the given method.
     *
     * @param method The method of interest
     * @param beanMapping options coming from bean mapping method
     *
     * @return The subclass mappings for the given method
     */
    private Set<SubclassMappingOptions> getSubclassMappings(List<Parameter> sourceParameters, Type resultType,
                                                            ExecutableElement method, BeanMappingOptions beanMapping,
                                                            SubclassValidator validator) {
        return new RepeatableSubclassMappings( beanMapping, sourceParameters, resultType, validator )
                        .getProcessedAnnotations( method );
    }

    /**
     * Retrieves the conditions configured via {@code @Condition} from the given method.
     *
     * @param method     The method of interest
     * @param parameters
     * @return The condition options for the given method
     */

    private Set<ConditionOptions> getConditionOptions(ExecutableElement method, List<Parameter> parameters) {
        return new MetaConditions( parameters ).getProcessedAnnotations( method );
    }

    private class DeclaredMappingOptions {
        private final BeanMappingOptions beanMapping;
        private final Set<MappingOptions> mappings;
        private final IterableMappingOptions iterableMapping;
        private final MapMappingOptions mapMapping;
        private final EnumMappingOptions enumMapping;
        private final Set<ValueMappingOptions> valueMappings;

        DeclaredMappingOptions(ExecutableElement method, MapperOptions mapperOptions) {
            beanMapping = BeanMappingOptions.getInstanceOn(
                BeanMappingGem.instanceOn( method ), mapperOptions, method, messager, typeUtils, typeFactory
            );
            mappings = getMappings( method, beanMapping );
            iterableMapping = IterableMappingOptions.fromGem(
                IterableMappingGem.instanceOn( method ), mapperOptions, method, messager, typeUtils
            );
            mapMapping = MapMappingOptions.fromGem(
                MapMappingGem.instanceOn( method ), mapperOptions, method, messager, typeUtils
            );
            enumMapping = EnumMappingOptions.getInstanceOn(
                method, mapperOptions, enumTransformationStrategies, messager
            );
            valueMappings = new RepeatValueMappings().getProcessedAnnotations( method );
        }
    }

    private class RepeatableMappings extends RepeatableAnnotations<MappingGem, MappingsGem, MappingOptions> {
        private BeanMappingOptions beanMappingOptions;

        RepeatableMappings(BeanMappingOptions beanMappingOptions) {
            super( elementUtils, MAPPING_FQN, MAPPINGS_FQN );
            this.beanMappingOptions = beanMappingOptions;
        }

        @Override
        protected MappingGem singularInstanceOn(Element element) {
            return MappingGem.instanceOn( element );
        }

        @Override
        protected MappingsGem multipleInstanceOn(Element element) {
            return MappingsGem.instanceOn( element );
        }

        @Override
        protected void addInstance(MappingGem gem, Element method, Set<MappingOptions> mappings) {
            MappingOptions.addInstance(
                                       gem,
                                       (ExecutableElement) method,
                                       beanMappingOptions,
                                       messager,
                                       typeUtils,
                                       mappings );
        }

        @Override
        protected void addInstances(MappingsGem gem, Element method, Set<MappingOptions> mappings) {
            MappingOptions.addInstances(
                                        gem,
                                        (ExecutableElement) method,
                                        beanMappingOptions,
                                        messager,
                                        typeUtils,
                                        mappings );
        }
    }

    private class RepeatableSubclassMappings
        extends RepeatableAnnotations<SubclassMappingGem, SubclassMappingsGem, SubclassMappingOptions> {
        private final List<Parameter> sourceParameters;
        private final Type resultType;
        private SubclassValidator validator;
        private BeanMappingOptions beanMappingOptions;

        RepeatableSubclassMappings(BeanMappingOptions beanMappingOptions, List<Parameter> sourceParameters,
                                   Type resultType, SubclassValidator validator) {
            super( elementUtils, SUB_CLASS_MAPPING_FQN, SUB_CLASS_MAPPINGS_FQN );
            this.beanMappingOptions = beanMappingOptions;
            this.sourceParameters = sourceParameters;
            this.resultType = resultType;
            this.validator = validator;
        }

        @Override
        protected SubclassMappingGem singularInstanceOn(Element element) {
            return SubclassMappingGem.instanceOn( element );
        }

        @Override
        protected SubclassMappingsGem multipleInstanceOn(Element element) {
            return SubclassMappingsGem.instanceOn( element );
        }

        @Override
        protected void addInstance(SubclassMappingGem gem,
                                   Element method,
                                   Set<SubclassMappingOptions> mappings) {
            SubclassMappingOptions.addInstance(
                                               gem,
                                               (ExecutableElement) method,
                                               beanMappingOptions,
                                               messager,
                                               typeUtils,
                                               mappings,
                                               sourceParameters,
                                               resultType,
                                               validator );
        }

        @Override
        protected void addInstances(SubclassMappingsGem gem,
                                    Element method,
                                    Set<SubclassMappingOptions> mappings) {
            SubclassMappingOptions.addInstances(
                                                gem,
                                                (ExecutableElement) method,
                                                beanMappingOptions,
                                                messager,
                                                typeUtils,
                                                mappings,
                                                sourceParameters,
                                                resultType,
                                                validator );
        }
    }

    private class RepeatValueMappings
        extends RepeatableAnnotations<ValueMappingGem, ValueMappingsGem, ValueMappingOptions> {

        protected RepeatValueMappings() {
            super( elementUtils, VALUE_MAPPING_FQN, VALUE_MAPPINGS_FQN );
        }

        @Override
        protected ValueMappingGem singularInstanceOn(Element element) {
            return ValueMappingGem.instanceOn( element );
        }

        @Override
        protected ValueMappingsGem multipleInstanceOn(Element element) {
            return ValueMappingsGem.instanceOn( element );
        }

        @Override
        protected void addInstance(ValueMappingGem gem, Element source, Set<ValueMappingOptions> mappings) {
            ValueMappingOptions valueMappingOptions = ValueMappingOptions.fromMappingGem( gem );
            mappings.add( valueMappingOptions );
        }

        @Override
        protected void addInstances(ValueMappingsGem gems, Element source, Set<ValueMappingOptions> mappings) {
            ValueMappingOptions.fromMappingsGem( gems, (ExecutableElement) source, messager, mappings );
        }
    }

    private class MetaConditions extends MetaAnnotations<ConditionGem, ConditionOptions> {

        protected final List<Parameter> parameters;

        protected MetaConditions(List<Parameter> parameters) {
            super( elementUtils, CONDITION_FQN );
            this.parameters = parameters;
        }

        @Override
        protected ConditionGem instanceOn(Element element) {
            return ConditionGem.instanceOn( element );
        }

        @Override
        protected void addInstance(ConditionGem gem, Element source, Set<ConditionOptions> values) {
            ConditionOptions options = ConditionOptions.getInstanceOn(
                gem,
                (ExecutableElement) source,
                parameters,
                messager
            );
            if ( options != null ) {
                values.add( options );
            }
        }
    }

    private class IgnoredConditions extends RepeatableAnnotations<IgnoredGem, IgnoredListGem, MappingOptions> {

        protected final Set<MappingOptions> processedAnnotations;

        protected IgnoredConditions( Set<MappingOptions> processedAnnotations ) {
            super( elementUtils, IGNORED_FQN, IGNORED_LIST_FQN );
            this.processedAnnotations = processedAnnotations;
        }

        @Override
        protected IgnoredGem singularInstanceOn(Element element) {
            return IgnoredGem.instanceOn( element );
        }

        @Override
        protected IgnoredListGem multipleInstanceOn(Element element) {
            return IgnoredListGem.instanceOn( element );
        }

        @Override
        protected void addInstance(IgnoredGem gem, Element method, Set<MappingOptions> mappings) {
            IgnoredGem ignoredGem = IgnoredGem.instanceOn( method );
            if ( ignoredGem == null ) {
                ignoredGem = gem;
            }
            String prefix = ignoredGem.prefix().get();
            for ( String target : ignoredGem.targets().get() ) {
                String realTarget = target;
                if ( !prefix.isEmpty() ) {
                    realTarget = prefix + "." + target;
                }
                MappingOptions mappingOptions = MappingOptions.forIgnore( realTarget );
                if ( processedAnnotations.contains( mappingOptions ) || mappings.contains( mappingOptions ) ) {
                    messager.printMessage( method, Message.PROPERTYMAPPING_DUPLICATE_TARGETS, realTarget );
                }
                else {
                    mappings.add( mappingOptions );
                }
            }
        }

        @Override
        protected void addInstances(IgnoredListGem gem, Element method, Set<MappingOptions> mappings) {
            IgnoredListGem ignoredListGem = IgnoredListGem.instanceOn( method );
            for ( IgnoredGem ignoredGem : ignoredListGem.value().get() ) {
                addInstance( ignoredGem, method, mappings );
            }
        }
    }

}
