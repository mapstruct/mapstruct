/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.ap.test.inheritfromconfig.GenericPrototypeMappings.CompetingConfig;
import org.mapstruct.ap.test.inheritfromconfig.GenericPrototypeMappings.GenericConfig;
import org.mapstruct.ap.test.inheritfromconfig.GenericPrototypeMappings.PaymentConfig;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ErroneousGenericPrototypeMappings {

    @MapperConfig
    public interface FirstOverride extends GenericConfig<PaymentSource, PaymentTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "first")
        PaymentTarget template(PaymentSource source);
    }

    @MapperConfig(config = FirstOverride.class)
    public interface SecondOverride extends GenericConfig<PaymentSource, PaymentTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "second")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = SecondOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface IndependentOverridesMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = PaymentConfig.class)
    public interface SpecializedResult extends GenericConfig<PaymentSource, DetailedTarget> {
    }

    @Mapper(config = SpecializedResult.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DifferentResultsMapper {
        DetailedTarget map(PaymentSource source);
    }

    public interface TaggedPrototype<S, T, Tag> {
        @Mapping(target = "paymentId", source = "id")
        T template(S source);
    }

    @MapperConfig
    public interface FirstTag extends TaggedPrototype<PaymentSource, PaymentTarget, String> {
    }

    @MapperConfig(config = FirstTag.class)
    public interface SecondTag extends TaggedPrototype<PaymentSource, PaymentTarget, Integer> {
    }

    @Mapper(config = SecondTag.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DifferentTagsMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = GenericConfig.class)
    public interface OverloadedConfig extends GenericConfig<DetailedSource, DetailedTarget> {
        @Mapping(target = "paymentId", constant = "overload")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = OverloadedConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface OverloadedMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = CompetingConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface CompetingMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = GenericPrototypeMappings.DetailedOverride.class)
    public interface UnrelatedConfig {
        @Mapping(target = "paymentId", constant = "unrelated")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = UnrelatedConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface UnrelatedMapper {
        PaymentTarget map(PaymentSource source);

        DetailedTarget map(DetailedSource source);
    }

}
