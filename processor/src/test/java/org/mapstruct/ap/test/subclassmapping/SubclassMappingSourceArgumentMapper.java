/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.subclassmapping;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.SubclassMapping;
import org.mapstruct.ap.test.subclassmapping.mappables.Car;
import org.mapstruct.ap.test.subclassmapping.mappables.CarDto;
import org.mapstruct.ap.test.subclassmapping.mappables.Vehicle;
import org.mapstruct.ap.test.subclassmapping.mappables.VehicleDto;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SubclassMappingSourceArgumentMapper {

    SubclassMappingSourceArgumentMapper INSTANCE = Mappers.getMapper( SubclassMappingSourceArgumentMapper.class );

    // Both source parameters are applicable for the subclass mapping:
    // the last applicable one, 'vehicle', is taken as the source argument.
    @SubclassMapping( source = Car.class, target = CarDto.class )
    @Mapping( source = "vehicle.vehicleManufacturingCompany", target = "maker" )
    VehicleDto map( Object extra, Vehicle vehicle );

    // Reversed: the last applicable one, 'extra', is taken as the source argument.
    @SubclassMapping( source = Car.class, target = CarDto.class )
    @Mapping( source = "vehicle.vehicleManufacturingCompany", target = "maker" )
    VehicleDto mapReversed( Vehicle vehicle, Object extra );

    // The trailing 'String' parameter is not applicable and must not be taken:
    // 'vehicle' remains the last applicable source parameter.
    @SubclassMapping( source = Car.class, target = CarDto.class )
    @Mapping( source = "vehicle.vehicleManufacturingCompany", target = "maker" )
    VehicleDto mapWithNotApplicableAtEnd( Object extra, Vehicle vehicle, String notApplicable );

    // Reversed with a trailing not applicable parameter:
    // 'extra' remains the last applicable source parameter.
    @SubclassMapping( source = Car.class, target = CarDto.class )
    @Mapping( source = "vehicle.vehicleManufacturingCompany", target = "maker" )
    VehicleDto mapReversedWithNotApplicableAtEnd( Vehicle vehicle, Object extra, String notApplicable );
}
