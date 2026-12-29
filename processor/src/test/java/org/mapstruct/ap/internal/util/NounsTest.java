/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class NounsTest {

    @Test
    public void testSingularizeVesPlurals() {
        // nouns ending in -f
        assertThat( Nouns.singularize( "leaves" ) ).isEqualTo( "leaf" );
        assertThat( Nouns.singularize( "loaves" ) ).isEqualTo( "loaf" );
        assertThat( Nouns.singularize( "thieves" ) ).isEqualTo( "thief" );
        assertThat( Nouns.singularize( "hooves" ) ).isEqualTo( "hoof" );
        assertThat( Nouns.singularize( "scarves" ) ).isEqualTo( "scarf" );
        assertThat( Nouns.singularize( "wharves" ) ).isEqualTo( "wharf" );
        assertThat( Nouns.singularize( "dwarves" ) ).isEqualTo( "dwarf" );
        assertThat( Nouns.singularize( "wolves" ) ).isEqualTo( "wolf" );
        assertThat( Nouns.singularize( "shelves" ) ).isEqualTo( "shelf" );
        assertThat( Nouns.singularize( "halves" ) ).isEqualTo( "half" );
        assertThat( Nouns.singularize( "calves" ) ).isEqualTo( "calf" );

        // nouns ending in -fe keep the e
        assertThat( Nouns.singularize( "lives" ) ).isEqualTo( "life" );
        assertThat( Nouns.singularize( "knives" ) ).isEqualTo( "knife" );
        assertThat( Nouns.singularize( "wives" ) ).isEqualTo( "wife" );
    }

    @Test
    public void testSingularizeGreekPlurals() {
        assertThat( Nouns.singularize( "criteria" ) ).isEqualTo( "criterion" );
        assertThat( Nouns.singularize( "phenomena" ) ).isEqualTo( "phenomenon" );
        assertThat( Nouns.singularize( "data" ) ).isEqualTo( "datum" );
        assertThat( Nouns.singularize( "bacteria" ) ).isEqualTo( "bacterium" );
    }

    @Test
    public void testSingularizeCommonPlurals() {
        assertThat( Nouns.singularize( "children" ) ).isEqualTo( "child" );
        assertThat( Nouns.singularize( "people" ) ).isEqualTo( "person" );
        assertThat( Nouns.singularize( "statuses" ) ).isEqualTo( "status" );
        assertThat( Nouns.singularize( "classes" ) ).isEqualTo( "class" );
        assertThat( Nouns.singularize( "boxes" ) ).isEqualTo( "box" );
        assertThat( Nouns.singularize( "categories" ) ).isEqualTo( "category" );
    }
}
