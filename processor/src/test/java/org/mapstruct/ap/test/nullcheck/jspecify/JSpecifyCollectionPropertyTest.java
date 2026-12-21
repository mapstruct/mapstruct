/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.jspecify;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.WithJSpecify;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("1243")
@WithJSpecify
class JSpecifyCollectionPropertyTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses({
        NullMarkedCollectionSourceBean.class,
        NullMarkedCollectionTargetBean.class,
        JSpecifyCollectionPropertyMapper.class
    })
    void collectionPropertyWithNonNullSourceSkipsNullCheck() {
        generatedSource.addComparisonToFixtureFor( JSpecifyCollectionPropertyMapper.class );

        NullMarkedCollectionSourceBean source = new NullMarkedCollectionSourceBean();
        source.setValues( List.of( "a", "b", "c" ) );

        NullMarkedCollectionTargetBean target = JSpecifyCollectionPropertyMapper.INSTANCE.map( source );

        assertThat( target ).isNotNull();
        assertThat( target.getValues() ).containsExactly( "a", "b", "c" );
        assertThat( target.getValues() ).isNotSameAs( source.getValues() );
        target.getValues().add( "d" );
        assertThat( target.getValues() ).containsExactly( "a", "b", "c", "d" );
    }

    @ProcessorTest
    @IssueKey("4118")
    @WithClasses({
        NullMarkedCollectionContainer.class,
        NullMarkedCollectionContainerMapper.class
    })
    void nonNullCollectionsAndMapsAreCopiedForNewTarget() {
        NullMarkedCollectionContainer source = new NullMarkedCollectionContainer();
        source.setList( List.of( "one" ) );
        source.setMap( Map.of( "k", "v" ) );
        source.setEnumSet( EnumSet.of( NullMarkedCollectionContainer.SampleEnum.A ) );

        NullMarkedCollectionContainer copied = NullMarkedCollectionContainerMapper.INSTANCE.copy( source );

        assertThat( copied.getList() ).isNotSameAs( source.getList() ).containsExactly( "one" );
        assertThat( copied.getMap() ).isNotSameAs( source.getMap() ).containsEntry( "k", "v" );
        assertThat( copied.getEnumSet() ).isNotSameAs( source.getEnumSet() )
            .containsExactly( NullMarkedCollectionContainer.SampleEnum.A );

        NullMarkedCollectionContainer form = new NullMarkedCollectionContainer();
        form.setList( List.of( "two" ) );
        form.setMap( Map.of( "k2", "v2" ) );
        form.setEnumSet( EnumSet.of( NullMarkedCollectionContainer.SampleEnum.B ) );

        NullMarkedCollectionContainerMapper.INSTANCE.patch( form, copied );

        assertThat( copied.getList() ).containsExactly( "two" );
        assertThat( copied.getMap() ).containsEntry( "k2", "v2" ).hasSize( 1 );
        assertThat( copied.getEnumSet() ).containsExactly( NullMarkedCollectionContainer.SampleEnum.B );
    }
}
