/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.dependency;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.mapstruct.BeanMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.SourceParameterCondition;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AddressMapper {

    AddressMapper INSTANCE = Mappers.getMapper( AddressMapper.class );

    @Mappings({
        @Mapping(target = "surName", source = "lastName", dependsOn = "middleName"),
        @Mapping(target = "middleName", dependsOn = "givenName"),
        @Mapping(target = "givenName", source = "firstName")
    })
    AddressDto addressToDto(Address address);

    @Mappings({
        @Mapping(target = "lastName", dependsOn = { "firstName", "middleName" })
    })
    PersonDto personToDto(Person person);

    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    @Mapping(target = "surName", source = "lastName", dependsOn = "middleName")
    @Mapping(target = "middleName", expression = "java(\"J.\")", dependsOn = "givenName")
    @Mapping(target = "givenName", constant = "Bob")
    AddressDto withConstantAndExpression(Address address);

    @Mapping(target = "surName", source = "address.lastName", dependsOn = "middleName")
    @Mapping(target = "middleName", source = "person.middleName", dependsOn = "givenName")
    @Mapping(target = "givenName", source = "address.firstName")
    AddressDto fromTwoSources(Address address, Person person);

    @Mapping(target = "surName", source = "lastName", dependsOn = "middleName")
    @Mapping(target = "middleName", constant = "J.", dependsOn = "givenName")
    @Mapping(target = "givenName", source = "firstName")
    AddressDto withConstantBetweenProperties(Optional<Address> address);

    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    @Mapping(target = "surName", source = "lastName", dependsOn = "middleName")
    @Mapping(target = "middleName", constant = "J.", dependsOn = "givenName")
    @Mapping(target = "givenName", source = "firstName")
    AddressDto withSourceCondition(Address address, @Context AtomicInteger checks);

    @SourceParameterCondition
    default boolean isPresent(Address address, @Context AtomicInteger checks) {
        checks.incrementAndGet();
        return address != null;
    }
}
