/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-28T19:07:50+0530",
    comments = "version: , compiler: Eclipse JDT (Batch) 3.20.0.v20191203-2131, environment: Java 21.0.13.1 (Eclipse Adoptium)"
)
public class MapKeyMapperImpl implements MapKeyMapper {

    private final Map<String, String> renameKeyMappings;
    private final Map<Long, String> renameKeyMappings1;
    private final Map<String, String> renameIntoKeyMappings;
    private final Map<String, String> escapedKeyMappings;

    public MapKeyMapperImpl() {
        this.renameKeyMappings = new LinkedHashMap<>();
        this.renameKeyMappings.put( "Cash_Amount", "value" );
        this.renameKeyMappings.put( "Date_Of_Money_Movement", "valueDate" );

        this.renameKeyMappings1 = new LinkedHashMap<>();
        this.renameKeyMappings1.put( 42L, "headquarters" );

        this.renameIntoKeyMappings = new LinkedHashMap<>();
        this.renameIntoKeyMappings.put( "old", "new" );

        this.escapedKeyMappings = new LinkedHashMap<>();
        this.escapedKeyMappings.put( "quoted\"key", "line\nbreak" );
    }

    @Override
    public Map<String, String> rename(Map<String, String> source) {
        if ( source == null ) {
            return null;
        }

        Map<String, String> map = new LinkedHashMap<>( Math.max( (int) ( source.size() / .75f ) + 1, 16 ) );

        for ( java.util.Map.Entry<String, String> entry : source.entrySet() ) {
            String key;
            if ( this.renameKeyMappings.containsKey( entry.getKey() ) ) {
                key = this.renameKeyMappings.get( entry.getKey() );
            }
            else {
                key = entry.getKey();
            }
            String value = entry.getValue();
            map.put( key, value );
        }

        return map;
    }

    @Override
    public Map<String, String> rename(Map<Long, String> source, int context) {
        if ( source == null ) {
            return null;
        }

        Map<String, String> map = new LinkedHashMap<>( Math.max( (int) ( source.size() / .75f ) + 1, 16 ) );

        for ( java.util.Map.Entry<Long, String> entry : source.entrySet() ) {
            String key;
            if ( this.renameKeyMappings1.containsKey( entry.getKey() ) ) {
                key = this.renameKeyMappings1.get( entry.getKey() );
            }
            else {
                key = company( entry.getKey() );
            }
            String value = entry.getValue();
            map.put( key, value );
        }

        return map;
    }

    @Override
    public void renameInto(Map<String, String> source, Map<String, String> target) {
        if ( source == null ) {
            return;
        }

        target.clear();

        for ( java.util.Map.Entry<String, String> entry : source.entrySet() ) {
            String key;
            if ( this.renameIntoKeyMappings.containsKey( entry.getKey() ) ) {
                key = this.renameIntoKeyMappings.get( entry.getKey() );
            }
            else {
                key = entry.getKey();
            }
            String value = entry.getValue();
            target.put( key, value );
        }
    }

    @Override
    public Map<String, String> escaped(Map<String, String> source) {
        if ( source == null ) {
            return null;
        }

        Map<String, String> map = new LinkedHashMap<>( Math.max( (int) ( source.size() / .75f ) + 1, 16 ) );

        for ( java.util.Map.Entry<String, String> entry : source.entrySet() ) {
            String key;
            if ( this.escapedKeyMappings.containsKey( entry.getKey() ) ) {
                key = this.escapedKeyMappings.get( entry.getKey() );
            }
            else {
                key = entry.getKey();
            }
            String value = entry.getValue();
            map.put( key, value );
        }

        return map;
    }

    @Override
    public Map<String, String> unchanged(Map<String, String> source) {
        if ( source == null ) {
            return null;
        }

        Map<String, String> map = new LinkedHashMap<>( Math.max( (int) ( source.size() / .75f ) + 1, 16 ) );

        for ( java.util.Map.Entry<String, String> entry : source.entrySet() ) {
            String key = entry.getKey();
            String value = entry.getValue();
            map.put( key, value );
        }

        return map;
    }
}
