/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.nullcheck.redundant;

import java.util.Optional;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-18T21:37:14+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13 (Eclipse Adoptium)"
)
public class FooMapperImpl implements FooMapper {

    @Override
    public void updateFoo(FooSource input, FooTarget toUpdate, boolean baz) {
        if ( input == null ) {
            return;
        }

        toUpdate.setBar( input.getBar() );
        toUpdate.setQux( input.getQux() );
    }

    @Override
    public void updateFoo(FooSource input, FooTarget toUpdate, boolean baz, int bay) {
        if ( input == null ) {
            return;
        }

        toUpdate.setBar( input.getBar() );
        toUpdate.setQux( input.getQux() );
    }

    @Override
    public FooTarget getUpdatedFooTarget(FooSource input, FooTarget toUpdate, boolean baz) {
        if ( input == null ) {
            return toUpdate;
        }

        toUpdate.setBar( input.getBar() );
        toUpdate.setQux( input.getQux() );

        return toUpdate;
    }

    @Override
    public FooTarget map(FooSourceNested input, FooTarget toUpdate, boolean baz) {
        if ( input == null ) {
            return toUpdate;
        }

        toUpdate.setBar( inputNestedBar( input ) );

        return toUpdate;
    }

    @Override
    public FooTarget create(FooSource input, boolean baz) {
        if ( input == null ) {
            return null;
        }

        FooTarget fooTarget = new FooTarget();

        fooTarget.setBar( input.getBar() );
        fooTarget.setQux( input.getQux() );

        return fooTarget;
    }

    @Override
    public FooImmutableTarget createImmutable(FooSource input, boolean baz) {
        if ( input == null ) {
            return null;
        }

        String bar = null;
        bar = input.getBar();
        String qux = null;
        qux = input.getQux();

        FooImmutableTarget fooImmutableTarget = new FooImmutableTarget( bar, qux );

        return fooImmutableTarget;
    }

    @Override
    public FooTarget createWithDefault(FooSource input, boolean baz) {

        FooTarget fooTarget = new FooTarget();

        if ( input != null ) {
            fooTarget.setBar( input.getBar() );
            fooTarget.setQux( input.getQux() );
        }

        return fooTarget;
    }

    @Override
    public FooImmutableTarget createImmutableWithDefault(FooSource input, boolean baz) {

        String bar = null;
        String qux = null;
        if ( input != null ) {
            bar = input.getBar();
            qux = input.getQux();
        }

        FooImmutableTarget fooImmutableTarget = new FooImmutableTarget( bar, qux );

        return fooImmutableTarget;
    }

    @Override
    public FooTarget createBarWithDefault(FooSource input, boolean baz) {

        FooTarget fooTarget = new FooTarget();

        if ( input != null ) {
            fooTarget.setBar( input.getBar() );
        }

        return fooTarget;
    }

    @Override
    public void updateFromOptional(Optional<FooSource> input, FooTarget toUpdate, boolean baz) {
        if ( input.isEmpty() ) {
            return;
        }

        if ( input.isPresent() ) {
            FooSource inputValue = input.get();

            toUpdate.setBar( inputValue.getBar() );
            toUpdate.setQux( inputValue.getQux() );
        }
    }

    @Override
    public void updateBarFromOptional(Optional<FooSource> input, FooTarget toUpdate, boolean baz) {
        if ( input.isEmpty() ) {
            return;
        }

        if ( input.isPresent() ) {
            FooSource inputValue = input.get();

            toUpdate.setBar( inputValue.getBar() );
        }
    }

    @Override
    public FooTarget merge(FooSource first, FooSource second) {
        if ( first == null && second == null ) {
            return null;
        }

        FooTarget fooTarget = new FooTarget();

        if ( first != null ) {
            fooTarget.setBar( first.getBar() );
        }
        if ( second != null ) {
            fooTarget.setQux( second.getQux() );
        }

        return fooTarget;
    }

    private String inputNestedBar(FooSourceNested fooSourceNested) {
        FooSource nested = fooSourceNested.getNested();
        if ( nested == null ) {
            return null;
        }
        return nested.getBar();
    }
}
