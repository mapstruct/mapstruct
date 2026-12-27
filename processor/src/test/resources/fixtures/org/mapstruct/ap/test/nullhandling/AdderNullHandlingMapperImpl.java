/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.stream.Stream;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-27T09:01:49+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13 (Eclipse Adoptium)"
)
class AdderNullHandlingMapperImpl implements AdderNullHandlingMapper {

    @Override
    public AdderTarget fromStream(StreamSource source) {
        if ( source == null ) {
            return null;
        }

        AdderTarget adderTarget = new AdderTarget();

        Stream<String> value = source.getValues();
        if ( value != null ) {
            value.forEach( adderTarget::addValue );
        }

        return adderTarget;
    }
}
