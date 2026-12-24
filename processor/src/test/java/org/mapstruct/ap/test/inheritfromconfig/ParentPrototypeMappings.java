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
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.ap.test.inheritfromconfig.shared.RootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ParentPrototypeMappings {

    @MapperConfig(config = RootConfig.class)
    public interface MiddleConfig {
    }

    @MapperConfig(config = MiddleConfig.class)
    public interface LeafConfig {
    }

    @Mapper(config = LeafConfig.class)
    public interface NamedMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = LeafConfig.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
    public interface ReverseMapper {
        @InheritInverseConfiguration(name = "template")
        PaymentSource reverse(PaymentTarget target);
    }

    @Mapper(config = LeafConfig.class)
    public interface UpdateMapper {
        @InheritConfiguration(name = "template")
        @Mapping(target = "description", constant = "local")
        void update(PaymentSource source, @MappingTarget PaymentTarget target);
    }

    @Mapper(config = LeafConfig.class)
    public interface LocalOverrideMapper {
        @InheritConfiguration(name = "template")
        @Mapping(target = "paymentId", constant = "local-id")
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(
        config = RootConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG
    )
    public interface ForwardConfig {
    }

    @MapperConfig(config = ForwardConfig.class)
    public interface ForwardChild {
    }

    @Mapper(config = ForwardChild.class)
    public interface AutoForwardMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(
        config = RootConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_REVERSE_FROM_CONFIG
    )
    public interface ReverseConfig {
    }

    @MapperConfig(config = ReverseConfig.class)
    public interface ReverseChild {
    }

    @Mapper(config = ReverseChild.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
    public interface AutoReverseMapper {
        PaymentSource reverse(PaymentTarget target);
    }

    @MapperConfig(
        config = RootConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG
    )
    public interface AllConfig {
        @Mapping(target = "paymentId", source = "description")
        PaymentSource reverseTemplate(PaymentTarget target);
    }

    @Mapper(config = AllConfig.class)
    public interface AutoAllMapper {
        PaymentTarget map(PaymentSource source);
    }

}
