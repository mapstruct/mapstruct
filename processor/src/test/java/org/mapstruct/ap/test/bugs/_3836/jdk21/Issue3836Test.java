/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3836.jdk21;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.Compiler;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses({
    Issue3836Mapper.class,
    ReturnDefaultMapper.class,
    SealedAnimalMapper.class,
    Animal.class,
    Dog.class,
    Cat.class,
    AnimalDto.class
})
@IssueKey("3836")
class Issue3836Test {

    // The current version of the Eclipse compiler we use does not support records
    @ProcessorTest(Compiler.JDK)
    void shouldMapSealedInterfaceToConcreteRecordWithoutDefaultElseMapping() {
        Issue3836Mapper mapper = Mappers.getMapper( Issue3836Mapper.class );

        assertThat( mapper.map( new Issue3836Mapper.FromA( 1 ) ) )
            .isEqualTo( new Issue3836Mapper.To( 1 ) );
        assertThat( mapper.map( new Issue3836Mapper.FromB( 2 ) ) )
            .isEqualTo( new Issue3836Mapper.To( 2 ) );
        assertThat( mapper.map( (Issue3836Mapper.From) null ) )
            .isNull();
    }

    @ProcessorTest(Compiler.JDK)
    void shouldReturnDefaultForNullWithReturnDefaultStrategy() {
        ReturnDefaultMapper mapper = Mappers.getMapper( ReturnDefaultMapper.class );

        assertThat( mapper.map( (Issue3836Mapper.From) null ) )
            .isEqualTo( new Issue3836Mapper.To( 0 ) );
    }

    @ProcessorTest(Compiler.JDK)
    void shouldMapNonAbstractSealedClassDirectly() {
        SealedAnimalMapper mapper = Mappers.getMapper( SealedAnimalMapper.class );

        assertThat( mapper.map( new Animal( "Rex" ) ).getName() ).isEqualTo( "Rex" );
    }
}
