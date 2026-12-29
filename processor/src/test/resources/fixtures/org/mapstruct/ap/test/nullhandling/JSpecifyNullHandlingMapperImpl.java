/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-27T09:01:49+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13 (Eclipse Adoptium)"
)
class JSpecifyNullHandlingMapperImpl implements JSpecifyNullHandlingMapper {

    @Override
    public void presenceSetToNull(Source source, Target target) {
        if ( source == null ) {
            return;
        }

        if ( source.hasValue() ) {
            target.setValue( source.getValue() );
        }
    }

    @Override
    public void presenceSetToDefault(Source source, Target target) {
        if ( source == null ) {
            return;
        }

        if ( source.hasValue() ) {
            target.setValue( source.getValue() );
        }
        else {
            target.setValue( "" );
        }
    }
}
