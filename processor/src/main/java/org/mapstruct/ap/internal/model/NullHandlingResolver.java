/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model;

import org.mapstruct.ap.internal.gem.NullValueCheckStrategyGem;
import org.mapstruct.ap.internal.gem.NullValuePropertyMappingStrategyGem;
import org.mapstruct.ap.internal.model.assignment.NullHandling;
import org.mapstruct.ap.internal.model.assignment.NullHandling.Otherwise;
import org.mapstruct.ap.internal.model.common.Assignment;
import org.mapstruct.ap.internal.model.common.PresenceCheck;
import org.mapstruct.ap.internal.model.common.SourceRHS;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.model.presence.NullPresenceCheck;
import org.mapstruct.ap.internal.model.presence.OptionalPresenceCheck;
import org.mapstruct.ap.internal.util.Message;
import org.mapstruct.ap.internal.util.accessor.Nullability;

import static org.mapstruct.ap.internal.gem.NullValueCheckStrategyGem.ALWAYS;
import static org.mapstruct.ap.internal.gem.NullValuePropertyMappingStrategyGem.CLEAR;
import static org.mapstruct.ap.internal.gem.NullValuePropertyMappingStrategyGem.IGNORE;
import static org.mapstruct.ap.internal.gem.NullValuePropertyMappingStrategyGem.SET_TO_DEFAULT;
import static org.mapstruct.ap.internal.gem.NullValuePropertyMappingStrategyGem.SET_TO_NULL;

/**
 * Decides when a value is assigned to a target property, and what happens otherwise.
 * <p>
 * New rules about null handling of property assignments belong here. The assignment wrappers and their templates only
 * print this decision and must not decide it again. A few related decisions are still made elsewhere:
 * <ul>
 * <li>{@code PropertyMapping} checks the result for a target that is not nullable</li>
 * <li>{@code CollectionAssignmentBuilder} falls back from {@code SET_TO_DEFAULT} to {@code IGNORE} if no empty instance
 * can be created, and decides when a collection is copied</li>
 * <li>{@code GetterWrapperForCollectionsAndMaps.ftl} decides when the collection returned by a getter is cleared</li>
 * </ul>
 * <p>
 * The variables of the source have to be final before one of the {@code for} methods is called, since the checks refer
 * to them.
 *
 * @author Filip Hrisafov
 */
class NullHandlingResolver {

    private final MappingBuilderContext ctx;
    private final SourceRHS sourceRHS;
    private final String targetPropertyName;
    private final Type targetType;
    private final NullValueCheckStrategyGem nvcs;
    private final NullValuePropertyMappingStrategyGem nvpms;
    private final boolean hasDefaultValueOrDefaultExpression;

    /**
     * @param ctx the mapping builder context
     * @param sourceRHS the source of the property mapping
     * @param targetPropertyName the name of the target property
     * @param targetType the type of the target property
     * @param nvcs the null value check strategy
     * @param nvpms the null value property mapping strategy, {@code null} if the method is not an update method
     * @param hasDefaultValueOrDefaultExpression whether the mapping defines a default value or a default expression
     */
    NullHandlingResolver(MappingBuilderContext ctx, SourceRHS sourceRHS, String targetPropertyName, Type targetType,
                         NullValueCheckStrategyGem nvcs, NullValuePropertyMappingStrategyGem nvpms,
                         boolean hasDefaultValueOrDefaultExpression) {
        this.ctx = ctx;
        this.sourceRHS = sourceRHS;
        this.targetPropertyName = targetPropertyName;
        this.targetType = targetType;
        this.nvcs = nvcs;
        this.nvpms = nvpms;
        this.hasDefaultValueOrDefaultExpression = hasDefaultValueOrDefaultExpression;
    }

    /**
     * Checks whether the source has to be checked before it is passed to a setter
     *
     * @param rhs the source right hand side
     * @return whether to include a null / presence check or not
     */
    boolean setterNeedsSourceCheck(Assignment rhs) {
        if ( rhs.getSourceType().isPrimitive() && rhs.getSourcePresenceCheckerReference() == null ) {
            // If the source type is primitive or it doesn't have a presence checker then
            // we shouldn't do a null check
            return false;
        }

        if ( rhs.needsParameterNullCheck() ) {
            return true;
        }

        // JSpecify: source @NonNull means the value is guaranteed non-null, skip all checks
        if ( isSourceJSpecifyNonNull() ) {
            ctx.getMessager().note( 2,
                Message.PROPERTYMAPPING_JSPECIFY_SKIP_NULL_CHECK_NON_NULL_SOURCE,
                targetPropertyName
            );
            return false;
        }

        if ( rhs.getSourcePresenceCheckerReference() != null ) {
            // There is an explicit source presence check method -> do a null / presence check
            return true;
        }

        if ( nvpms == SET_TO_DEFAULT || nvpms == IGNORE ) {
            // NullValuePropertyMapping is SET_TO_DEFAULT or IGNORE -> do a null check
            return true;
        }

        if ( hasDefaultValueOrDefaultExpression ) {
            // If there is default value defined then a check is needed
            return true;
        }

        if ( nvcs == ALWAYS ) {
            // NullValueCheckStrategy is ALWAYS -> do a null check
            return true;
        }

        return false;
    }

    /**
     * @param rhs the source right hand side
     * @param needsSourceCheck whether the source has to be checked, see {@link #setterNeedsSourceCheck(Assignment)}
     * @param valueVariableName the variable with the evaluated value, {@code null} if the value is not checked
     *
     * @return the null handling for calling a setter
     */
    NullHandling forSetter(Assignment rhs, boolean needsSourceCheck, String valueVariableName) {
        PresenceCheck sourceCheck = null;
        if ( rhs.getSourcePresenceCheckerReference() != null || needsSourceCheck || defaultApplies( rhs ) ) {
            // An explicit presence check is always done, even if the source is @NonNull according to JSpecify
            sourceCheck = sourceCheck( rhs );
        }

        Otherwise strategy = otherwiseByStrategy();
        if ( strategy == Otherwise.SET_TO_NULL && !needsSourceCheck ) {
            // Unlike SET_TO_DEFAULT, SET_TO_NULL is not done when there is only an explicit presence check
            strategy = Otherwise.NOTHING;
        }

        return new NullHandling(
            sourceCheck,
            valueVariableName != null ? new NullPresenceCheck( valueVariableName ) : null,
            defaultValueOr( rhs, strategy ),
            strategy
        );
    }

    /**
     * Checks whether the source has to be checked before it is passed to an update method
     *
     * @param rhs the source right hand side
     * @return whether to include a null / presence check or not
     */
    boolean updateNeedsSourceCheck(Assignment rhs) {
        if ( rhs.isSourceReferenceParameter() ) {
            // The parameter has been checked at the start of the method.
            // #4184: this also ignores an explicit presence check
            return false;
        }

        // JSpecify: source @NonNull means no null check needed
        return rhs.needsParameterNullCheck() || !isSourceJSpecifyNonNull();
    }

    /**
     * @param rhs the source right hand side
     * @param needsSourceCheck whether the source has to be checked, see {@link #updateNeedsSourceCheck(Assignment)}
     *
     * @return the null handling for calling an update method
     */
    NullHandling forUpdate(Assignment rhs, boolean needsSourceCheck) {
        if ( !needsSourceCheck ) {
            return NullHandling.none();
        }

        PresenceCheck sourceCheck = rhs.getSourcePresenceCheckerReference();
        if ( sourceCheck == null ) {
            // #4141: this should be checkFor, so that an Optional is checked with isPresent
            sourceCheck = new NullPresenceCheck( sourceVariable( rhs ) );
        }

        // A default value is not supported here, it is silently ignored
        return new NullHandling( sourceCheck, null, otherwiseByStrategy() );
    }

    /**
     * @param rhs the source right hand side
     *
     * @return the null handling for looping over the source and calling an adder
     */
    NullHandling forAdder(Assignment rhs) {
        return new NullHandling(
            sourceCheck( rhs ),
            null,
            defaultValueOr( rhs, Otherwise.NOTHING )
        );
    }

    /**
     * @param rhs the source right hand side
     *
     * @return the null handling for copying an array
     */
    NullHandling forArrayCopy(Assignment rhs) {
        return new NullHandling( sourceCheck( rhs ), null, defaultValueOr( rhs, otherwiseByStrategy() ) );
    }

    /**
     * Checks whether the source of a collection or map has to be checked before it is passed to a setter
     *
     * @param rhs the source right hand side
     * @return whether to include a null / presence check or not
     */
    boolean collectionSetterNeedsSourceCheck(Assignment rhs) {
        // JSpecify: source @NonNull means the value is guaranteed non-null, skip the wrapper.
        // The nullability of the assignment itself only describes its result and not the source.
        if ( isSourceJSpecifyNonNull() ) {
            ctx.getMessager().note( 2,
                Message.PROPERTYMAPPING_JSPECIFY_SKIP_NULL_CHECK_NON_NULL_SOURCE,
                targetPropertyName
            );
            return false;
        }

        if ( rhs.getSourcePresenceCheckerReference() != null ) {
            // If there is a source presence check then we should do a null check
            return true;
        }

        if ( nvcs == ALWAYS || hasDefaultValueOrDefaultExpression ) {
            // NullValueCheckStrategy is ALWAYS or there is a default value -> do a null check
            return true;
        }

        if ( nvpms == SET_TO_DEFAULT ) {
            // NullValuePropertyMappingStrategy is SET_TO_DEFAULT -> do a null check
            return true;
        }

        // a direct assignment is always checked
        return rhs.getType().isDirect();
    }

    /**
     * @param rhs the source right hand side
     * @param valueVariableName the variable for the evaluated collection or map
     *
     * @return the null handling for passing a collection or map to a setter
     */
    NullHandling forCollectionSetter(Assignment rhs, String valueVariableName) {
        Otherwise strategy = otherwiseByStrategy();
        return forCollection( rhs, valueVariableName, strategy, strategy );
    }

    /**
     * @param rhs the source right hand side
     * @param valueVariableName the variable for the evaluated collection or map
     *
     * @return the null handling for updating the collection or map of the target
     */
    NullHandling forExistingCollection(Assignment rhs, String valueVariableName) {
        Otherwise strategy = nvpms == CLEAR ? Otherwise.CLEAR : otherwiseByStrategy();
        // The strategy is not applied if there is an explicit presence check
        Otherwise otherwise = rhs.getSourcePresenceCheckerReference() != null ? Otherwise.NOTHING : strategy;
        return forCollection( rhs, valueVariableName, otherwise, strategy );
    }

    /**
     * @param rhs the source right hand side
     * @param valueVariableName the variable for the evaluated collection or map
     *
     * @return the null handling for an update method, when the collection or map of the target is {@code null}
     */
    NullHandling forMissingCollection(Assignment rhs, String valueVariableName) {
        // The target is already null, so there is nothing to do for the other strategies.
        // The strategy is not applied if there is an explicit presence check
        boolean setToDefault = nvpms == SET_TO_DEFAULT && rhs.getSourcePresenceCheckerReference() == null;
        // The imports are covered by forExistingCollection
        return forCollection(
            rhs,
            valueVariableName,
            setToDefault ? Otherwise.SET_TO_DEFAULT : Otherwise.NOTHING,
            Otherwise.NOTHING
        );
    }

    /**
     * @param rhs the source right hand side
     * @param valueVariableName the variable for the evaluated collection or map
     *
     * @return the null handling for adding to the collection or map returned by the getter of the target
     */
    NullHandling forCollectionGetter(Assignment rhs, String valueVariableName) {
        return forCollection( rhs, valueVariableName, Otherwise.NOTHING, Otherwise.NOTHING );
    }

    /**
     * @param valueVariableName the variable for the evaluated constant or expression
     *
     * @return the null handling for adding a constant or an expression to the collection or map returned by the getter
     * of the target
     */
    static NullHandling forConstantCollectionGetter(String valueVariableName) {
        return new NullHandling( null, new NullPresenceCheck( valueVariableName ), Otherwise.NOTHING );
    }

    /**
     * An explicit presence check is done on the source, otherwise the evaluated value is checked.
     */
    private NullHandling forCollection(Assignment rhs, String valueVariableName, Otherwise otherwise,
                                       Otherwise strategy) {
        PresenceCheck presenceCheck = rhs.getSourcePresenceCheckerReference();
        return new NullHandling(
            presenceCheck,
            presenceCheck == null ? new NullPresenceCheck( valueVariableName ) : null,
            defaultValueOr( rhs, otherwise ),
            strategy
        );
    }

    private PresenceCheck sourceCheck(Assignment rhs) {
        PresenceCheck presenceCheck = rhs.getSourcePresenceCheckerReference();
        return presenceCheck != null ? presenceCheck : checkFor( rhs.getSourceType(), sourceVariable( rhs ) );
    }

    /**
     * The only place that decides how to check whether a variable of a certain type has a value.
     */
    private PresenceCheck checkFor(Type type, String variable) {
        if ( type.isOptionalType() ) {
            return new OptionalPresenceCheck( variable, ctx.getVersionInformation() );
        }
        return new NullPresenceCheck( variable );
    }

    private static String sourceVariable(Assignment rhs) {
        return rhs.getSourceLocalVarName() != null ? rhs.getSourceLocalVarName() : rhs.getSourceReference();
    }

    /**
     * The default value takes precedence over everything else.
     */
    private Otherwise defaultValueOr(Assignment rhs, Otherwise otherwise) {
        return defaultApplies( rhs ) ? Otherwise.DEFAULT_VALUE : otherwise;
    }

    private Otherwise otherwiseByStrategy() {
        if ( nvpms == SET_TO_DEFAULT ) {
            return Otherwise.SET_TO_DEFAULT;
        }
        if ( nvpms == SET_TO_NULL && !targetType.isPrimitive() ) {
            return Otherwise.SET_TO_NULL;
        }
        return Otherwise.NOTHING;
    }

    /**
     * A primitive source always has a value, unless there is a presence check for it.
     */
    private boolean defaultApplies(Assignment rhs) {
        return hasDefaultValueOrDefaultExpression
            && ( !rhs.getSourceType().isPrimitive() || rhs.getSourcePresenceCheckerReference() != null );
    }

    /**
     * The nullability of the source property decides whether the source can be {@code null}.
     * The nullability of an assignment (e.g. a mapping method) only describes its result.
     *
     * @return {@code true} if the source property is non-null according to JSpecify
     */
    private boolean isSourceJSpecifyNonNull() {
        Nullability sourceNullability = sourceRHS.getSourceNullability();
        return sourceNullability.isNonNullable()
            && sourceNullability.getCause() == Nullability.NullabilityCause.JSPECIFY;
    }
}
