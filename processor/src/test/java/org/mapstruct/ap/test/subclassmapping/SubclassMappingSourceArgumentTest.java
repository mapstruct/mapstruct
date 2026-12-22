/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.subclassmapping;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.test.subclassmapping.mappables.Car;
import org.mapstruct.ap.test.subclassmapping.mappables.CarDto;
import org.mapstruct.ap.test.subclassmapping.mappables.Vehicle;
import org.mapstruct.ap.test.subclassmapping.mappables.VehicleDto;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;

@WithClasses({
    Car.class,
    CarDto.class,
    Vehicle.class,
    VehicleDto.class,
})
public class SubclassMappingSourceArgumentTest {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses( SubclassMappingSourceArgumentMapper.class )
    void lastApplicableSourceParameterIsUsed() {
        SubclassMappingSourceArgumentMapper mapper = SubclassMappingSourceArgumentMapper.INSTANCE;

        Car car = buildCar();

        // Both source parameters are applicable: the last applicable one, 'vehicle', is used.
        VehicleDto result = mapper.map( new Object(), car );
        assertThat( result ).isInstanceOf( CarDto.class );
        assertThat( ( (CarDto) result ).isManual() ).isTrue();
        assertThat( result.getName() ).isEqualTo( "car" );
        assertThat( result.getMaker() ).isEqualTo( "company" );

        // Else branch: 'vehicle' is the source argument but not a Car, so the base mapping is
        // used. 'extra' holds a Car but must be ignored since it is not the source argument.
        Vehicle vehicle = buildVehicle();

        result = mapper.map( car, vehicle );
        assertThat( result ).isInstanceOf( VehicleDto.class ).isNotInstanceOf( CarDto.class );
        assertThat( result.getName() ).isEqualTo( "vehicle" );
        assertThat( result.getMaker() ).isEqualTo( "company" );
    }

    @ProcessorTest
    @WithClasses( SubclassMappingSourceArgumentMapper.class )
    void lastApplicableSourceParameterIsUsedInReverseOrder() {
        SubclassMappingSourceArgumentMapper mapper = SubclassMappingSourceArgumentMapper.INSTANCE;

        Car car = buildCar();

        // Reversed: the last applicable one, 'extra', is used. If 'vehicle' were used,
        // the plain Vehicle would not match the subclass mapping and a VehicleDto would be returned.
        VehicleDto result = mapper.mapReversed( buildVehicle(), car );
        assertThat( result ).isInstanceOf( CarDto.class );
        assertThat( ( (CarDto) result ).isManual() ).isTrue();
        assertThat( result.getName() ).isEqualTo( "car" );
        assertThat( result.getMaker() ).isEqualTo( "company" );

        // Else branch: 'extra' is the source argument but not a Car, so the base mapping is
        // used. 'vehicle' holds a Car but must be ignored since it is not the source argument.
        result = mapper.mapReversed( car, new Object() );
        assertThat( result ).isInstanceOf( VehicleDto.class ).isNotInstanceOf( CarDto.class );
        assertThat( result.getName() ).isEqualTo( "car" );
        assertThat( result.getMaker() ).isEqualTo( "company" );
    }

    @ProcessorTest
    @WithClasses( SubclassMappingSourceArgumentMapper.class )
    void lastApplicableSourceParameterIsUsedWithNotApplicableAtEnd() {
        SubclassMappingSourceArgumentMapper mapper = SubclassMappingSourceArgumentMapper.INSTANCE;

        Car car = buildCar();

        // The trailing not applicable parameter is skipped: 'vehicle' is used.
        VehicleDto result = mapper.mapWithNotApplicableAtEnd( new Object(), car, "notApplicable" );
        assertThat( result ).isInstanceOf( CarDto.class );
        assertThat( ( (CarDto) result ).isManual() ).isTrue();
        assertThat( result.getName() ).isEqualTo( "car" );
        assertThat( result.getMaker() ).isEqualTo( "company" );

        // Else branch: 'vehicle' is the source argument but not a Car, so the base mapping is
        // used. 'extra' holds a Car but must be ignored since it is not the source argument.
        Vehicle vehicle = buildVehicle();

        result = mapper.mapWithNotApplicableAtEnd( car, vehicle, "notApplicable" );
        assertThat( result ).isInstanceOf( VehicleDto.class ).isNotInstanceOf( CarDto.class );
        assertThat( result.getName() ).isEqualTo( "vehicle" );
        assertThat( result.getMaker() ).isEqualTo( "company" );
    }

    @ProcessorTest
    @WithClasses( SubclassMappingSourceArgumentMapper.class )
    void lastApplicableSourceParameterIsUsedInReverseOrderWithNotApplicableAtEnd() {
        SubclassMappingSourceArgumentMapper mapper = SubclassMappingSourceArgumentMapper.INSTANCE;

        Car car = buildCar();

        // Reversed with a trailing not applicable parameter: 'extra' is used.
        VehicleDto result = mapper.mapReversedWithNotApplicableAtEnd( buildVehicle(), car, "notApplicable" );
        assertThat( result ).isInstanceOf( CarDto.class );
        assertThat( ( (CarDto) result ).isManual() ).isTrue();
        assertThat( result.getName() ).isEqualTo( "car" );
        assertThat( result.getMaker() ).isEqualTo( "company" );

        // Else branch: 'extra' is the source argument but not a Car, so the base mapping is
        // used. 'vehicle' holds a Car but must be ignored since it is not the source argument.
        result = mapper.mapReversedWithNotApplicableAtEnd( car, new Object(), "notApplicable" );
        assertThat( result ).isInstanceOf( VehicleDto.class ).isNotInstanceOf( CarDto.class );
        assertThat( result.getName() ).isEqualTo( "car" );
        assertThat( result.getMaker() ).isEqualTo( "company" );
    }

    @ProcessorTest
    @WithClasses( SubclassMappingSourceArgumentMapper.class )
    void generatedCodeUsesTheLastApplicableSourceParameter() {
        generatedSource.addComparisonToFixtureFor( SubclassMappingSourceArgumentMapper.class );
    }

    private Car buildCar() {
        Car car = new Car();
        car.setName( "car" );
        car.setManual( true );
        car.setVehicleManufacturingCompany( "company" );
        return car;
    }

    private Vehicle buildVehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setName( "vehicle" );
        vehicle.setVehicleManufacturingCompany( "company" );
        return vehicle;
    }
}
