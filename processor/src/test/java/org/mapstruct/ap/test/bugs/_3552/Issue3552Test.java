/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3552;

import java.util.Collections;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.WithJSpecify;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Filip Hrisafov
 */
@IssueKey("3552")
@WithClasses({
    Room.class,
    RoomUpdate.class
})
class Issue3552Test {

    @ProcessorTest
    @WithClasses(Issue3552Mapper.class)
    void shouldSetCollectionsAndMapsWithoutReadAccessorToNull() {
        Room room = Issue3552Mapper.INSTANCE.updateSetToNull( new RoomUpdate(), existingRoom() );

        assertThat( room.getName() ).isNull();
        assertThat( room.getPhotos() ).isNull();
        assertThat( room.getSizes() ).isNull();
        assertThat( room.getTags() ).isNull();
        assertThat( room.getAttributes() ).isNull();
    }

    @ProcessorTest
    @WithClasses(Issue3552Mapper.class)
    void shouldSetCollectionsAndMapsWithoutReadAccessorToDefault() {
        Room room = Issue3552Mapper.INSTANCE.updateSetToDefault( new RoomUpdate(), existingRoom() );

        assertThat( room.getName() ).isEmpty();
        assertThat( room.getPhotos() ).isEmpty();
        assertThat( room.getSizes() ).isEmpty();
        assertThat( room.getTags() ).isEmpty();
        assertThat( room.getAttributes() ).isEmpty();
    }

    @ProcessorTest
    @WithClasses(Issue3552Mapper.class)
    void shouldKeepCollectionsAndMapsWithoutReadAccessorWhenIgnoring() {
        Room room = Issue3552Mapper.INSTANCE.updateIgnore( new RoomUpdate(), existingRoom() );

        assertThat( room.getName() ).isEqualTo( "existing" );
        assertThat( room.getPhotos() ).containsExactly( "existing" );
        assertThat( room.getSizes() ).containsExactly( "existing" );
        assertThat( room.getTags() ).containsExactly( "existing" );
        assertThat( room.getAttributes() ).containsOnlyKeys( "existing" );
    }

    @ProcessorTest
    @WithJSpecify
    @WithClasses(Issue3552NonNullParameterMapper.class)
    void shouldApplyStrategyWhenMappingMethodDoesNotAcceptNull() {
        Room room = Issue3552NonNullParameterMapper.INSTANCE.updateSetToNull( new RoomUpdate(), existingRoom() );
        assertThat( room.getSizes() ).isNull();

        room = Issue3552NonNullParameterMapper.INSTANCE.updateSetToDefault( new RoomUpdate(), existingRoom() );
        assertThat( room.getSizes() ).isEmpty();
    }

    @ProcessorTest
    @WithClasses(Issue3552EnumMapper.class)
    void shouldSetEnumSetToDefaultAndKeepEnumMap() {
        Issue3552EnumMapper.Target target = new Issue3552EnumMapper.Target();
        target.names.put( Issue3552EnumMapper.Color.RED, "red" );
        Issue3552EnumMapper.INSTANCE.update( new Issue3552EnumMapper.Source(), target );

        assertThat( target.colors ).isEmpty();
        // an EnumMap cannot be created without arguments
        assertThat( target.names ).containsOnlyKeys( Issue3552EnumMapper.Color.RED );

        Issue3552EnumMapper.TargetWithGetters targetWithGetters = new Issue3552EnumMapper.TargetWithGetters();
        targetWithGetters.names.put( Issue3552EnumMapper.Color.RED, "red" );
        Issue3552EnumMapper.INSTANCE.update( new Issue3552EnumMapper.Source(), targetWithGetters );

        assertThat( targetWithGetters.getColors() ).isEmpty();
        assertThat( targetWithGetters.getNames() ).containsOnlyKeys( Issue3552EnumMapper.Color.RED );
    }

    @ProcessorTest
    @WithClasses(Issue3552TargetImmutableMapper.class)
    void shouldApplyStrategyForTargetImmutable() {
        Issue3552TargetImmutableMapper.Source source = new Issue3552TargetImmutableMapper.Source( null );

        Issue3552TargetImmutableMapper.Target target = new Issue3552TargetImmutableMapper.Target();
        Issue3552TargetImmutableMapper.INSTANCE.updateSetToNull( source, target );
        assertThat( target.getValues() ).isNull();

        target = new Issue3552TargetImmutableMapper.Target();
        Issue3552TargetImmutableMapper.INSTANCE.updateSetToDefault( source, target );
        assertThat( target.getValues() ).isEmpty();
    }

    private static Room.Builder existingRoom() {
        return Room.builder()
            .name( "existing" )
            .photos( Collections.singletonList( "existing" ) )
            .sizes( Collections.singletonList( "existing" ) )
            .tags( Collections.singletonList( "existing" ) )
            .attributes( Collections.singletonMap( "existing", "value" ) );
    }
}
