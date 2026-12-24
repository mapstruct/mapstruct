/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conditional.expression;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ConditionalExpressionUpdateMapper {

    ConditionalExpressionUpdateMapper INSTANCE = Mappers.getMapper( ConditionalExpressionUpdateMapper.class );

    @Mapping(
        source = ".",
        target = "vehicle",
        conditionExpression = "java(!source.isPedestrian())"
    )
    Target update(Source source, @MappingTarget Target target);

    Vehicle updateVehicle(Source source, @MappingTarget Vehicle target);

    class Source {
        private boolean pedestrian;
        private String plate;

        public boolean isPedestrian() {
            return pedestrian;
        }

        public void setPedestrian(boolean pedestrian) {
            this.pedestrian = pedestrian;
        }

        public String getPlate() {
            return plate;
        }

        public void setPlate(String plate) {
            this.plate = plate;
        }
    }

    class Target {
        private Vehicle vehicle;

        public Vehicle getVehicle() {
            return vehicle;
        }

        public void setVehicle(Vehicle vehicle) {
            this.vehicle = vehicle;
        }
    }

    class Vehicle {
        private String plate;

        public String getPlate() {
            return plate;
        }

        public void setPlate(String plate) {
            this.plate = plate;
        }
    }
}
