/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.kotlin.noarg

import org.mapstruct.Mapper
import org.mapstruct.factory.Mappers

/**
 * Same as the annotation that `kotlin("plugin.jpa")` uses (`@Entity`, `@Embeddable`, ...) for the no-arg plugin.
 */
annotation class NoArg

/**
 * The no-arg plugin adds a deprecated parameterless secondary constructor.
 * The class has no setters, so it can only be mapped through its primary constructor.
 */
@NoArg
class AddressEntity(val street: String, val city: String)

class AddressDto(val street: String, val city: String)

@Mapper
interface AddressMapper {

    fun toEntity(dto: AddressDto): AddressEntity

    fun toEntities(dtos: List<AddressDto>): List<AddressEntity>

    companion object {
        @JvmField
        val INSTANCE: AddressMapper = Mappers.getMapper(AddressMapper::class.java)
    }
}
