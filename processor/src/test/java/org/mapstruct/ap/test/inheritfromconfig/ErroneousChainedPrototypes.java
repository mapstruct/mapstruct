/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.ap.test.inheritfromconfig.ParentPrototypeMappings.LeafConfig;
import org.mapstruct.ap.test.inheritfromconfig.shared.RootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ErroneousChainedPrototypes {

    @MapperConfig(config = RootConfig.class)
    public interface DuplicateNameConfig {
        @Mapping(target = "paymentId", constant = "child")
        PaymentTarget template(PaymentSource source);
    }

    @MapperConfig(config = RootConfig.class)
    public interface DifferentNameConfig {
        @Mapping(target = "paymentId", constant = "child")
        PaymentTarget childTemplate(PaymentSource source);
    }

    @Mapper(config = DuplicateNameConfig.class)
    public interface NamedMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = DuplicateNameConfig.class)
    public interface NamedReverseMapper {
        @InheritInverseConfiguration(name = "template")
        PaymentSource reverse(PaymentTarget target);
    }

    @Mapper(config = DuplicateNameConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DuplicateAutoMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = DuplicateNameConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_REVERSE_FROM_CONFIG)
    public interface DuplicateAutoReverseMapper {
        PaymentSource reverse(PaymentTarget target);
    }

    @Mapper(config = DifferentNameConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG)
    public interface DifferentAutoMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = LeafConfig.class)
    public interface WrongNameMapper {
        @InheritConfiguration(name = "unknown")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = DifferentNameConfig.class)
    public interface DifferentNamesWrongNameMapper {
        @InheritConfiguration(name = "unknown")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = LeafConfig.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
    public interface WrongReverseNameMapper {
        @InheritInverseConfiguration(name = "unknown")
        PaymentSource reverse(PaymentTarget target);
    }

    @MapperConfig
    public interface CycleRoot {
        @InheritConfiguration(name = "child")
        PaymentTarget root(PaymentSource source);
    }

    @MapperConfig(config = CycleRoot.class)
    public interface CycleChild {
        @InheritConfiguration(name = "root")
        PaymentTarget child(PaymentSource source);
    }

    @Mapper(config = CycleChild.class)
    public interface CycleMapper {
        @InheritConfiguration(name = "child")
        PaymentTarget map(PaymentSource source);
    }

}
