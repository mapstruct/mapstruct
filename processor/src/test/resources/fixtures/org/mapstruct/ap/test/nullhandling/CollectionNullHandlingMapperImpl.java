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
    date = "2026-12-27T09:01:48+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13 (Eclipse Adoptium)"
)
public class CollectionNullHandlingMapperImpl implements CollectionNullHandlingMapper {

    @Override
    public void existingWithPresenceSetToDefault(PresenceSource source, ListTarget target) {
        if ( source == null ) {
            return;
        }

        if ( target.getValues() != null ) {
            if ( source.hasValues() ) {
                target.getValues().clear();
                target.getValues().addAll( source.getValues() );
            }
        }
        else {
            if ( source.hasValues() ) {
                List<String> list = source.getValues();
                target.setValues( new ArrayList<>( list ) );
            }
        }
    }

    @Override
    public void existingWithPresenceClear(PresenceSource source, ListTarget target) {
        if ( source == null ) {
            return;
        }

        if ( target.getValues() != null ) {
            if ( source.hasValues() ) {
                target.getValues().clear();
                target.getValues().addAll( source.getValues() );
            }
        }
        else {
            if ( source.hasValues() ) {
                List<String> list = source.getValues();
                target.setValues( new ArrayList<>( list ) );
            }
        }
    }

    @Override
    public void getterOnlyUpdate(ListSource source, GetterTarget target) {
        if ( source == null ) {
            return;
        }

        if ( target.getValues() != null ) {
            target.getValues().clear();
            List<String> list = source.getValues();
            if ( list != null ) {
                target.getValues().addAll( list );
            }
        }
    }

    @Override
    public NoCopyTarget noCopyConstructor(NoCopySource source) {
        if ( source == null ) {
            return null;
        }

        NoCopyTarget noCopyTarget = new NoCopyTarget();

        NoCopyList noCopyList = source.getValues();
        if ( noCopyList != null ) {
            NoCopyList noCopyList1 = new NoCopyList();
            noCopyList1.addAll( noCopyList );
            noCopyTarget.setValues( noCopyList1 );
        }

        return noCopyTarget;
    }
}
