/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.collection.map.key;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

@IssueKey("3303")
@WithClasses(MapKeyMapper.class)
class MapKeyMappingTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource().addComparisonToFixtureFor( MapKeyMapper.class );

    @ProcessorTest
    void shouldRenameExplicitMapKeys() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put( "Cash_Amount", "5000" );
        source.put( "Date_Of_Money_Movement", "2026-12-28" );
        source.put( "Currency", "INR" );

        assertThat( MapKeyMapper.INSTANCE.rename( source ) ).containsExactly(
            entry( "value", "5000" ),
            entry( "valueDate", "2026-12-28" ),
            entry( "Currency", "INR" )
        );
    }

    @ProcessorTest
    void shouldUseTheSourceKeyBeforeNormalConversion() {
        Map<Long, String> source = new LinkedHashMap<>();
        source.put( 42L, "5000" );
        source.put( 43L, "6000" );
        assertThat( MapKeyMapper.INSTANCE.rename( source, 0 ) ).containsExactly(
            entry( "headquarters", "5000" ),
            entry( "company-43", "6000" )
        );
    }

    @ProcessorTest
    void shouldPreserveNullsAndHandleUpdateMappings() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put( "old", null );
        source.put( null, "value" );
        Map<String, String> target = new LinkedHashMap<>();
        target.put( "stale", "entry" );

        MapKeyMapper.INSTANCE.renameInto( source, target );

        assertThat( target ).containsExactly( entry( "new", null ), entry( null, "value" ) );
        assertThat( MapKeyMapper.INSTANCE.rename( null ) ).isNull();
        assertThat( MapKeyMapper.INSTANCE.unchanged( source ) ).isEqualTo( source );
    }

    @ProcessorTest
    void shouldEscapeStringConstants() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put( "quoted\"key", "first" );
        assertThat( MapKeyMapper.INSTANCE.escaped( source ) ).containsExactly( entry( "line\nbreak", "first" ) );
    }
}
