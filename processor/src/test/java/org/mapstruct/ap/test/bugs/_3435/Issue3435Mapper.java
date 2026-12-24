/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3435;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface Issue3435Mapper {

    Issue3435Mapper INSTANCE = Mappers.getMapper( Issue3435Mapper.class );

    Target map(Source source);

    static <T> TargetReference<T> toReference(SourceReference<T> source) {
        TargetReference<T> target = new TargetReference<>();
        target.id = source.id;
        return target;
    }

    static <T> SourceReference<T> toReference(TargetReference<T> source) {
        SourceReference<T> target = new SourceReference<>();
        target.id = source.id;
        return target;
    }

    interface Base<T> {
    }

    interface Left1<T> extends Base<T> {
    }

    interface Right1<T> extends Base<T> {
    }

    interface Left2<T> extends Left1<T>, Right1<T> {
    }

    interface Right2<T> extends Left1<T>, Right1<T> {
    }

    interface Left3<T> extends Left2<T>, Right2<T> {
    }

    interface Right3<T> extends Left2<T>, Right2<T> {
    }

    interface Left4<T> extends Left3<T>, Right3<T> {
    }

    interface Right4<T> extends Left3<T>, Right3<T> {
    }

    interface Left5<T> extends Left4<T>, Right4<T> {
    }

    interface Right5<T> extends Left4<T>, Right4<T> {
    }

    interface Left6<T> extends Left5<T>, Right5<T> {
    }

    interface Right6<T> extends Left5<T>, Right5<T> {
    }

    class SourceReference<T> implements Left6<T>, Right6<T> {
        private T id;

        public SourceReference() {
        }

        public SourceReference(T id) {
            this.id = id;
        }
    }

    class TargetReference<T> implements Left6<T>, Right6<T> {
        private T id;

        public T id() {
            return id;
        }
    }

    class Source {
        private final SourceReference<Long> reference;

        public Source(SourceReference<Long> reference) {
            this.reference = reference;
        }

        public SourceReference<Long> getReference() {
            return reference;
        }
    }

    class Target {
        private TargetReference<Long> reference;

        public TargetReference<Long> getReference() {
            return reference;
        }

        public void setReference(TargetReference<Long> reference) {
            this.reference = reference;
        }
    }
}
