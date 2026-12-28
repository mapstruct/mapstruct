/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4225;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;

@NullMarked
@Mapper
public interface Issue4225Mapper {

    ItemDto toDto(Item item);

    default <T> @Nullable Reference<T> toReference(@Nullable T id) {
        return id == null ? null : new Reference<>( id );
    }

    record Reference<T>(T id) {
    }

    record Item(Integer owner) {
    }

    class ItemDto {
        private Reference<Integer> owner = new Reference<>( 0 );

        public Reference<Integer> getOwner() {
            return owner;
        }

        public void setOwner(Reference<Integer> owner) {
            this.owner = owner;
        }
    }
}
