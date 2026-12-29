/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullhandling;

import java.util.Optional;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-27T09:42:02+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13 (Eclipse Adoptium)"
)
class PlainNullHandlingMapperImpl implements PlainNullHandlingMapper {

    @Override
    public void updateFromOptional(OptionalSource source, BeanTarget target) {
        if ( source == null ) {
            return;
        }

        if ( source.getBean() != null ) {
            if ( target.getBean() == null ) {
                target.setBean( new Bean() );
            }
            optionalBeanOptionalToBean( source.getBean(), target.getBean() );
        }
        else {
            target.setBean( null );
        }
    }

    @Override
    public void updateFromParameter(ParameterSource source, BeanTarget target) {
        if ( source == null ) {
            return;
        }

        if ( target.getBean() == null ) {
            target.setBean( new Bean() );
        }
        updateBeanFromParameter( source, target.getBean() );
    }

    @Override
    public void updateBeanFromParameter(ParameterSource source, Bean target) {
        if ( source == null ) {
            return;
        }

        target.setName( source.getName() );
    }

    @Override
    public void updateWithDefault(BeanSource source, BeanTarget target) {
        if ( source == null ) {
            return;
        }

        if ( source.getBean() != null ) {
            if ( target.getBean() == null ) {
                target.setBean( new Bean() );
            }
            updateBean( source.getBean(), target.getBean() );
        }
        else {
            target.setBean( null );
        }
    }

    @Override
    public void updateBean(Bean source, Bean target) {
        if ( source == null ) {
            return;
        }

        target.setName( source.getName() );
    }

    @Override
    public void updateWithMultilineCondition(BeanSource source, BeanTarget target) {
        if ( source == null ) {
            return;
        }

        if ( !"a b" .equals( source.getBean().getName() ) ) {
            if ( target.getBean() == null ) {
                target.setBean( new Bean() );
            }
            updateBean( source.getBean(), target.getBean() );
        }
        else {
            target.setBean( null );
        }
    }

    @Override
    public void defaultWins(ValueSource source, ValueTarget target) {
        if ( source == null ) {
            return;
        }

        if ( source.getValue() != null ) {
            target.setValue( source.getValue() );
        }
        else {
            target.setValue( "x" );
        }
    }

    @Override
    public void primitiveTarget(IntegerSource source, PrimitiveTarget target) {
        if ( source == null ) {
            return;
        }

        if ( source.getValue() != null ) {
            target.setValue( source.getValue() );
        }
    }

    protected void optionalBeanOptionalToBean(Optional<OptionalBean> optional, Bean mappingTarget) {
        if ( optional.isEmpty() ) {
            return;
        }

        OptionalBean optionalValue = optional.get();

        mappingTarget.setName( optionalValue.getName() );
    }
}
