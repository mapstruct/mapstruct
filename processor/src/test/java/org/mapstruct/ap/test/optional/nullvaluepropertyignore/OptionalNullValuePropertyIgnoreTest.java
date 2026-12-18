/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.optional.nullvaluepropertyignore;

import java.util.Optional;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for #4128: with {@code NullValuePropertyMappingStrategy.IGNORE} an
 * {@code Optional} source property must distinguish three states:
 * <ul>
 * <li>{@code null} - ignore the property and keep the existing target value</li>
 * <li>{@code Optional.empty()} - clear the property by setting {@code Optional.empty()}</li>
 * <li>{@code Optional.of(value)} - update the property with the wrapped value</li>
 * </ul>
 */
@WithClasses({
    OptionalNullValuePropertyIgnoreMapper.class, Source.class, Target.class
})
class OptionalNullValuePropertyIgnoreTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    void generatedCode() {
        generatedSource.addComparisonToFixtureFor( OptionalNullValuePropertyIgnoreMapper.class );
    }

    @ProcessorTest
    void optionalToOptionalWhenNullOnCreate() {
        Source source = new Source();

        Target target = OptionalNullValuePropertyIgnoreMapper.INSTANCE.map( source );
        assertThat( target.getOptionalToOptional() ).hasValue( "initial" );
    }

    @ProcessorTest
    void optionalToOptionalWhenEmptyOnCreate() {
        Source source = new Source();
        source.setOptionalToOptional( Optional.empty() );

        Target target = OptionalNullValuePropertyIgnoreMapper.INSTANCE.map( source );
        assertThat( target.getOptionalToOptional() ).isEmpty();
    }

    @ProcessorTest
    void optionalToOptionalWhenPresentOnCreate() {
        Source source = new Source();
        source.setOptionalToOptional( Optional.of( "some value" ) );

        Target target = OptionalNullValuePropertyIgnoreMapper.INSTANCE.map( source );
        assertThat( target.getOptionalToOptional() ).hasValue( "some value" );
    }

    @ProcessorTest
    void optionalToOptionalWhenNullOnUpdate() {
        Source source = new Source();

        Target target = new Target();
        OptionalNullValuePropertyIgnoreMapper.INSTANCE.update( source, target );
        assertThat( target.getOptionalToOptional() ).hasValue( "initial" );
    }

    @ProcessorTest
    void optionalToOptionalWhenEmptyOnUpdate() {
        Source source = new Source();
        source.setOptionalToOptional( Optional.empty() );

        Target target = new Target();
        OptionalNullValuePropertyIgnoreMapper.INSTANCE.update( source, target );
        assertThat( target.getOptionalToOptional() ).isEmpty();
    }

    @ProcessorTest
    void optionalToOptionalWhenPresentOnUpdate() {
        Source source = new Source();
        source.setOptionalToOptional( Optional.of( "some value" ) );

        Target target = new Target();
        OptionalNullValuePropertyIgnoreMapper.INSTANCE.update( source, target );
        assertThat( target.getOptionalToOptional() ).hasValue( "some value" );
    }

    @ProcessorTest
    void optionalToNonOptionalWhenNullOnCreate() {
        Source source = new Source();

        Target target = OptionalNullValuePropertyIgnoreMapper.INSTANCE.map( source );
        assertThat( target.getOptionalToNonOptional() ).isEqualTo( "initial" );
    }

    @ProcessorTest
    void optionalToNonOptionalWhenEmptyOnCreate() {
        Source source = new Source();
        source.setOptionalToNonOptional( Optional.empty() );

        Target target = OptionalNullValuePropertyIgnoreMapper.INSTANCE.map( source );
        assertThat( target.getOptionalToNonOptional() ).isEqualTo( "initial" );
    }

    @ProcessorTest
    void optionalToNonOptionalWhenPresentOnCreate() {
        Source source = new Source();
        source.setOptionalToNonOptional( Optional.of( "some value" ) );

        Target target = OptionalNullValuePropertyIgnoreMapper.INSTANCE.map( source );
        assertThat( target.getOptionalToNonOptional() ).isEqualTo( "some value" );
    }

    @ProcessorTest
    void optionalToNonOptionalWhenNullOnUpdate() {
        Source source = new Source();

        Target target = new Target();
        OptionalNullValuePropertyIgnoreMapper.INSTANCE.update( source, target );
        assertThat( target.getOptionalToNonOptional() ).isEqualTo( "initial" );
    }

    @ProcessorTest
    void optionalToNonOptionalWhenEmptyOnUpdate() {
        Source source = new Source();
        source.setOptionalToNonOptional( Optional.empty() );

        Target target = new Target();
        OptionalNullValuePropertyIgnoreMapper.INSTANCE.update( source, target );
        assertThat( target.getOptionalToNonOptional() ).isEqualTo( "initial" );
    }

    @ProcessorTest
    void optionalToNonOptionalWhenPresentOnUpdate() {
        Source source = new Source();
        source.setOptionalToNonOptional( Optional.of( "some value" ) );

        Target target = new Target();
        OptionalNullValuePropertyIgnoreMapper.INSTANCE.update( source, target );
        assertThat( target.getOptionalToNonOptional() ).isEqualTo( "some value" );
    }

}
