/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3993;

import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses({
    ConditionMapper.class,
    EntityMapper.class,
    PropertyChangedTracker.class,
    Model.class,
    Entity.class
})
class Issue3993Test {

    @ProcessorTest
    void shouldSelectConditionWithContextWhenContextIsPresent() {
        EntityMapper mapper = Mappers.getMapper( EntityMapper.class );

        Model model = new Model();
        model.setName( "Alice" );

        Entity created = mapper.map( model );
        assertThat( created.getName() ).isEqualTo( "Alice" );

        PropertyChangedTracker tracker = new PropertyChangedTracker();
        Entity existing = new Entity();
        mapper.update( model, existing, tracker );

        assertThat( existing.getName() ).isEqualTo( "Alice" );
        assertThat( tracker.isChanged() ).isTrue();
    }
}
