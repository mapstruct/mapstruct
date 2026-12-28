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
import org.mapstruct.ReportingPolicy;
import org.mapstruct.ap.test.inheritfromconfig.shared.BoundedConfig;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class TwoStepGenericMappings {

    @MapperConfig(config = BoundedConfig.class)
    public interface Config extends BoundedConfig<DetailedSource, DetailedTarget> {
        @InheritConfiguration(name = "template")
        @Mapping(target = "description", constant = "detail")
        PaymentTarget withDescription(PaymentSource source);
    }

    @Mapper(config = Config.class)
    public interface DetailedOnlyMapper {
        @InheritConfiguration(name = "withDescription")
        DetailedTarget mapDetailed(DetailedSource source);
    }

    @Mapper(config = Config.class)
    public interface BaseFirstMapper {
        @InheritConfiguration(name = "withDescription")
        PaymentTarget map(PaymentSource source);

        @InheritConfiguration(name = "withDescription")
        DetailedTarget mapDetailed(DetailedSource source);
    }

    @Mapper(config = Config.class)
    public interface IntermediateMapper {
        @InheritConfiguration(name = "base")
        DetailedTarget map(DetailedSource source);

        @InheritConfiguration(name = "template")
        PaymentTarget base(PaymentSource source);
    }

    @Mapper(config = Config.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
    public interface ReverseBaseFirstMapper {
        @InheritInverseConfiguration(name = "withDescription")
        PaymentSource reverse(PaymentTarget target);

        @InheritInverseConfiguration(name = "withDescription")
        DetailedSource reverseDetailed(DetailedTarget target);
    }

    @Mapper(config = Config.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
    public interface ReverseDetailedFirstMapper {
        @InheritInverseConfiguration(name = "withDescription")
        DetailedSource reverseDetailed(DetailedTarget target);

        @InheritInverseConfiguration(name = "withDescription")
        PaymentSource reverse(PaymentTarget target);
    }

}
