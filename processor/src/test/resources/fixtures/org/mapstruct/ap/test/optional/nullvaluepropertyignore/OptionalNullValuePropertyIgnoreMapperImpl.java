/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.optional.nullvaluepropertyignore;

import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-23T10:02:54+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.3 (Eclipse Adoptium)"
)
public class OptionalNullValuePropertyIgnoreMapperImpl implements OptionalNullValuePropertyIgnoreMapper {

    @Override
    public Target map(Source source) {
        if ( source == null ) {
            return null;
        }

        Target target = new Target();

        if ( source.getOptionalToOptional() != null ) {
            target.setOptionalToOptional( source.getOptionalToOptional() );
        }
        if ( source.getOptionalToNonOptional() != null && source.getOptionalToNonOptional().isPresent() ) {
            target.setOptionalToNonOptional( source.getOptionalToNonOptional().get() );
        }

        return target;
    }

    @Override
    public void update(Source source, Target target) {
        if ( source == null ) {
            return;
        }

        if ( source.getOptionalToOptional() != null ) {
            target.setOptionalToOptional( source.getOptionalToOptional() );
        }
        if ( source.getOptionalToNonOptional() != null && source.getOptionalToNonOptional().isPresent() ) {
            target.setOptionalToNonOptional( source.getOptionalToNonOptional().get() );
        }
    }
}
