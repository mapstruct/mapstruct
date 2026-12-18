/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.redundant;

import java.util.Optional;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses({
    FooMapper.class,
    FooSource.class,
    FooTarget.class,
    FooSourceNested.class,
    FooImmutableTarget.class
})
@IssueKey("3133")
class RedundantNullCheckTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    void generatedMapperShouldNotContainAnyRedundantNullChecks() {
        generatedSource.addComparisonToFixtureFor( FooMapper.class );
    }

    @ProcessorTest
    void returnDefaultShouldMapNullSourceWithoutException() {
        FooTarget target = FooMapper.INSTANCE.createWithDefault( null, true );
        assertThat( target.getBar() ).isNull();
        assertThat( target.getQux() ).isNull();

        FooImmutableTarget immutableTarget = FooMapper.INSTANCE.createImmutableWithDefault( null, true );
        assertThat( immutableTarget.getBar() ).isNull();
        assertThat( immutableTarget.getQux() ).isNull();

        assertThat( FooMapper.INSTANCE.createBarWithDefault( null, true ).getBar() ).isNull();
    }

    @ProcessorTest
    void shouldMapSourceWithoutPropertyChecks() {
        FooSource source = new FooSource();
        source.setBar( "bar" );
        source.setQux( "qux" );

        FooTarget target = FooMapper.INSTANCE.create( source, true );
        assertThat( target.getBar() ).isEqualTo( "bar" );
        assertThat( target.getQux() ).isEqualTo( "qux" );

        FooImmutableTarget immutableTarget = FooMapper.INSTANCE.createImmutable( source, true );
        assertThat( immutableTarget.getBar() ).isEqualTo( "bar" );
        assertThat( immutableTarget.getQux() ).isEqualTo( "qux" );

        FooTarget updated = new FooTarget();
        FooMapper.INSTANCE.updateFromOptional( Optional.of( source ), updated, true );
        assertThat( updated.getBar() ).isEqualTo( "bar" );
        assertThat( updated.getQux() ).isEqualTo( "qux" );

        FooTarget updatedBar = new FooTarget();
        FooMapper.INSTANCE.updateBarFromOptional( Optional.of( source ), updatedBar, true );
        assertThat( updatedBar.getBar() ).isEqualTo( "bar" );
        assertThat( updatedBar.getQux() ).isNull();
    }
}
