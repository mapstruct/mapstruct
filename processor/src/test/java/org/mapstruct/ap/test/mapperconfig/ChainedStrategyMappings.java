/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;
import org.mapstruct.ValueMapping;
import org.mapstruct.control.DeepClone;

@SuppressWarnings("VisibilityModifier")
public class ChainedStrategyMappings {

    public static class Source {
        public String value;
    }

    public static class Target {
        public String value = "initial";
    }

    public enum SourceValue {
        KNOWN,
        UNKNOWN
    }

    public enum TargetValue {
        KNOWN
    }

    public abstract static class Vehicle {
    }

    public static class Car extends Vehicle {
        public String model;
    }

    public static class UnknownVehicle extends Vehicle {
    }

    public abstract static class VehicleDto {
    }

    public static class CarDto extends VehicleDto {
        public String model;
    }

    public static class MappingException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public MappingException(String message) {
            super( message );
        }
    }

    @MapperConfig(
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unexpectedValueMappingException = MappingException.class,
        subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION,
        subclassExhaustiveException = MappingException.class
    )
    public interface Parent {
    }

    @MapperConfig(config = Parent.class)
    public interface Child {
    }

    @Mapper(config = Child.class)
    public interface StrategyMapper {

        Target map(Source source);

        @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.THROW_EXCEPTION)
        TargetValue map(SourceValue source);

        @SubclassMapping(source = Car.class, target = CarDto.class)
        VehicleDto map(Vehicle source);
    }

    public static class Node {
        public Leaf leaf;
    }

    public static class Leaf {
        public String value;
    }

    @MapperConfig(mappingControl = DeepClone.class)
    public interface CloneParent {
    }

    @MapperConfig(config = CloneParent.class)
    public interface CloneChild {
    }

    @Mapper(config = CloneChild.class)
    public interface CloneMapper {
        Node copy(Node source);
    }

}
