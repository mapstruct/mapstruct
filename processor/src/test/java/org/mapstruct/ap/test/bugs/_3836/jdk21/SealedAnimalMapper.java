/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3836.jdk21;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.SubclassMapping;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SealedAnimalMapper {

    AnimalDto map(Dog dog);

    AnimalDto map(Cat cat);

    @SubclassMapping(source = Dog.class, target = AnimalDto.class)
    @SubclassMapping(source = Cat.class, target = AnimalDto.class)
    AnimalDto map(Animal animal);
}
