/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4224;

import java.util.Optional;

import org.mapstruct.ap.test.bugs._4224.Issue4224Mapper.BeanTarget;
import org.mapstruct.ap.test.bugs._4224.Issue4224Mapper.ConstructorTarget;
import org.mapstruct.ap.test.bugs._4224.Issue4224Mapper.Source;
import org.mapstruct.ap.test.bugs._4224.Issue4224Mapper.StringTarget;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey( "4224" )
@WithClasses( Issue4224Mapper.class )
class Issue4224Test {

    @ProcessorTest
    void shouldMapOptionalSourceParameterToConstructorProperty() {
        ConstructorTarget target =
            Issue4224Mapper.INSTANCE.mapToConstructor( new Source( "name" ), Optional.of( "A" ) );

        assertThat( target.getName() ).isEqualTo( "name" );
        assertThat( target.getCode() ).contains( "A" );

        target = Issue4224Mapper.INSTANCE.mapToConstructor( new Source( "name" ), Optional.empty() );

        assertThat( target.getName() ).isEqualTo( "name" );
        assertThat( target.getCode() ).isEmpty();

        target = Issue4224Mapper.INSTANCE.mapToConstructor( null, Optional.of( "A" ) );

        assertThat( target.getName() ).isNull();
        assertThat( target.getCode() ).contains( "A" );

        assertThat( Issue4224Mapper.INSTANCE.mapToConstructor( null, Optional.empty() ) ).isNull();
    }

    @ProcessorTest
    void shouldMapOptionalSourceParameterToBeanProperty() {
        BeanTarget target = Issue4224Mapper.INSTANCE.mapToBean( new Source( "name" ), Optional.of( "A" ) );

        assertThat( target.getName() ).isEqualTo( "name" );
        assertThat( target.getCode() ).contains( "A" );

        target = Issue4224Mapper.INSTANCE.mapToBean( null, Optional.of( "A" ) );

        assertThat( target.getName() ).isNull();
        assertThat( target.getCode() ).contains( "A" );

        target = Issue4224Mapper.INSTANCE.mapToBean( new Source( "name" ), Optional.empty() );

        assertThat( target.getName() ).isEqualTo( "name" );
        assertThat( target.getCode() ).isNull();
    }

    @ProcessorTest
    void shouldMapOptionalSourceParameterToNonOptionalProperty() {
        StringTarget target = Issue4224Mapper.INSTANCE.mapToString( new Source( "name" ), Optional.of( "A" ) );

        assertThat( target.getName() ).isEqualTo( "name" );
        assertThat( target.getCode() ).isEqualTo( "A" );

        target = Issue4224Mapper.INSTANCE.mapToString( new Source( "name" ), Optional.empty() );

        assertThat( target.getName() ).isEqualTo( "name" );
        assertThat( target.getCode() ).isNull();
    }
}
