/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.subclassmapping;

import javax.annotation.processing.Generated;
import org.mapstruct.ap.test.subclassmapping.mappables.Car;
import org.mapstruct.ap.test.subclassmapping.mappables.CarDto;
import org.mapstruct.ap.test.subclassmapping.mappables.Vehicle;
import org.mapstruct.ap.test.subclassmapping.mappables.VehicleDto;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-22T23:02:51+0100",
    comments = "version: , compiler: javac, environment: Java 21.0.13.1 (Eclipse Adoptium)"
)
public class SubclassMappingSourceArgumentMapperImpl implements SubclassMappingSourceArgumentMapper {

    @Override
    public VehicleDto map(Object extra, Vehicle vehicle) {
        if ( extra == null && vehicle == null ) {
            return null;
        }

        if (vehicle instanceof Car) {
            return carToCarDto( (Car) vehicle );
        }
        else {
            VehicleDto vehicleDto = new VehicleDto();

            if ( vehicle != null ) {
                vehicleDto.setMaker( vehicle.getVehicleManufacturingCompany() );
                vehicleDto.setName( vehicle.getName() );
            }

            return vehicleDto;
        }
    }

    @Override
    public VehicleDto mapReversed(Vehicle vehicle, Object extra) {
        if ( vehicle == null && extra == null ) {
            return null;
        }

        if (extra instanceof Car) {
            return carToCarDto( (Car) extra );
        }
        else {
            VehicleDto vehicleDto = new VehicleDto();

            if ( vehicle != null ) {
                vehicleDto.setMaker( vehicle.getVehicleManufacturingCompany() );
                vehicleDto.setName( vehicle.getName() );
            }

            return vehicleDto;
        }
    }

    @Override
    public VehicleDto mapWithNotApplicableAtEnd(Object extra, Vehicle vehicle, String notApplicable) {
        if ( extra == null && vehicle == null && notApplicable == null ) {
            return null;
        }

        if (vehicle instanceof Car) {
            return carToCarDto( (Car) vehicle );
        }
        else {
            VehicleDto vehicleDto = new VehicleDto();

            if ( vehicle != null ) {
                vehicleDto.setMaker( vehicle.getVehicleManufacturingCompany() );
                vehicleDto.setName( vehicle.getName() );
            }

            return vehicleDto;
        }
    }

    @Override
    public VehicleDto mapReversedWithNotApplicableAtEnd(Vehicle vehicle, Object extra, String notApplicable) {
        if ( vehicle == null && extra == null && notApplicable == null ) {
            return null;
        }

        if (extra instanceof Car) {
            return carToCarDto( (Car) extra );
        }
        else {
            VehicleDto vehicleDto = new VehicleDto();

            if ( vehicle != null ) {
                vehicleDto.setMaker( vehicle.getVehicleManufacturingCompany() );
                vehicleDto.setName( vehicle.getName() );
            }

            return vehicleDto;
        }
    }

    protected CarDto carToCarDto(Car car) {

        CarDto carDto = new CarDto();

        carDto.setMaker( car.getVehicleManufacturingCompany() );
        carDto.setName( car.getName() );
        carDto.setManual( car.isManual() );

        return carDto;
    }
}
