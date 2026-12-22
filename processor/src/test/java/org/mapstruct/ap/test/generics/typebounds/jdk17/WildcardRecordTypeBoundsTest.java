/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.generics.typebounds.jdk17;

import org.mapstruct.ap.test.generics.typebounds.jdk17.WildcardRecordExtendsMapper.BoundImpl;
import org.mapstruct.ap.test.generics.typebounds.jdk17.WildcardRecordExtendsMapper.SourceRecord;
import org.mapstruct.ap.test.generics.typebounds.jdk17.WildcardRecordExtendsMapper.SourceRecordContainer;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.Compiler;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("2947")
@WithClasses(WildcardRecordExtendsMapper.class)
class WildcardRecordTypeBoundsTest {

    @ProcessorTest(Compiler.JDK)
    void mapsRecordComponentWithWildcard() {
        SourceRecord<BoundImpl> source = new SourceRecord<>( new BoundImpl( "Test contents" ) );

        assertThat( WildcardRecordExtendsMapper.INSTANCE.map( source ).data() ).isEqualTo( "Test contents" );
    }

    @ProcessorTest(Compiler.JDK)
    void mapsNestedRecordComponentWithWildcard() {
        SourceRecordContainer source =
            new SourceRecordContainer( new SourceRecord<>( new BoundImpl( "Test contents" ) ) );

        assertThat( WildcardRecordExtendsMapper.INSTANCE.map( source ).data() ).isEqualTo( "Test contents" );
    }
}
