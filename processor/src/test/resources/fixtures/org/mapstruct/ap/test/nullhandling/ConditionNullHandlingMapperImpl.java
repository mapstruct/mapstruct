/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-27T09:01:49+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13 (Eclipse Adoptium)"
)
class ConditionNullHandlingMapperImpl implements ConditionNullHandlingMapper {

    @Override
    public void update(Source source, Target target) {
        if ( source == null ) {
            return;
        }

        if ( check( source.getSourceValue(), "value", "sourceValue" ) ) {
            target.setValue( source.getSourceValue() );
        }
        else {
            target.setValue( null );
        }
        if ( check( source.getSourceBean(), "bean", "sourceBean" ) ) {
            if ( target.getBean() == null ) {
                target.setBean( new Bean() );
            }
            updateBean( source.getSourceBean(), target.getBean() );
        }
        else {
            target.setBean( null );
        }
        if ( target.getValues() != null ) {
            if ( check( source.getSourceValues(), "values", "sourceValues" ) ) {
                target.getValues().clear();
                target.getValues().addAll( source.getSourceValues() );
            }
        }
        else {
            if ( check( source.getSourceValues(), "values", "sourceValues" ) ) {
                List<String> list = source.getSourceValues();
                target.setValues( new ArrayList<>( list ) );
            }
        }
    }

    @Override
    public void updateBean(Bean source, Bean target) {
        if ( source == null ) {
            return;
        }

        if ( check( source.getName(), "name", "name" ) ) {
            target.setName( source.getName() );
        }
        else {
            target.setName( null );
        }
    }
}
