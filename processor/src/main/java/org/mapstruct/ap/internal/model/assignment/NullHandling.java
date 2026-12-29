/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.assignment;

import org.mapstruct.ap.internal.model.common.PresenceCheck;

/**
 * Describes when a value is assigned to a target property, and what happens otherwise. The templates only print it.
 * <p>
 * The source check is done before the assignment (e.g. a call to a mapping method) is evaluated, the value check is
 * done on its result.
 *
 * @author Filip Hrisafov
 */
public final class NullHandling {

    /**
     * What happens when one of the checks fails.
     */
    public enum Otherwise {
        NOTHING,
        DEFAULT_VALUE,
        SET_TO_NULL,
        SET_TO_DEFAULT,
        CLEAR
    }

    private static final NullHandling NONE = new NullHandling( null, null, Otherwise.NOTHING );

    private final PresenceCheck sourceCheck;
    private final PresenceCheck valueCheck;
    private final Otherwise otherwise;
    private final Otherwise strategy;

    public NullHandling(PresenceCheck sourceCheck, PresenceCheck valueCheck, Otherwise otherwise) {
        this( sourceCheck, valueCheck, otherwise, otherwise );
    }

    /**
     * @param sourceCheck the check on the source, {@code null} if there is none
     * @param valueCheck the check on the evaluated value, {@code null} if there is none
     * @param otherwise what happens when one of the checks fails
     * @param strategy what the strategy asks for, even if something else takes precedence. It is only used for the
     * imports, since default expressions can depend on them
     */
    public NullHandling(PresenceCheck sourceCheck, PresenceCheck valueCheck, Otherwise otherwise, Otherwise strategy) {
        this.sourceCheck = sourceCheck;
        this.valueCheck = valueCheck;
        this.otherwise = otherwise;
        this.strategy = strategy;
    }

    /**
     * @return the null handling for a value that is always assigned
     */
    public static NullHandling none() {
        return NONE;
    }

    /**
     * @return the check on the source, {@code null} if there is none
     */
    public PresenceCheck getSourceCheck() {
        return sourceCheck;
    }

    /**
     * @return the check on the evaluated value, {@code null} if there is none
     */
    public PresenceCheck getValueCheck() {
        return valueCheck;
    }

    public boolean isDefaultValue() {
        return otherwise == Otherwise.DEFAULT_VALUE;
    }

    public boolean isSetToNull() {
        return otherwise == Otherwise.SET_TO_NULL;
    }

    public boolean isSetToDefault() {
        return otherwise == Otherwise.SET_TO_DEFAULT;
    }

    public boolean isClear() {
        return otherwise == Otherwise.CLEAR;
    }

    public boolean isImportForNull() {
        return strategy == Otherwise.SET_TO_NULL;
    }

    public boolean isImportForDefault() {
        return strategy == Otherwise.SET_TO_DEFAULT;
    }
}
