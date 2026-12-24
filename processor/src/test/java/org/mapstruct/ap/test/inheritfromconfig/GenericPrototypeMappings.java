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
import org.mapstruct.ap.test.inheritfromconfig.shared.BoundedConfig;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@SuppressWarnings("VisibilityModifier")
public class GenericPrototypeMappings {

    public static class Merchant {
        public String id;
        public String paymentId;
        public String description;
    }

    public static class OtherTarget {
        public String paymentId;
        public String description;
    }

    @MapperConfig
    public interface GenericConfig<S, T> {
        @Mapping(target = "paymentId", source = "id")
        T template(S source);
    }

    @MapperConfig
    public interface PaymentConfig extends GenericConfig<PaymentSource, PaymentTarget> {
    }

    public interface Alias<S> extends GenericConfig<S, PaymentTarget> {
    }

    @MapperConfig
    public interface ViaAlias extends Alias<PaymentSource> {
    }

    @MapperConfig(config = ViaAlias.class)
    public interface SameTypes extends GenericConfig<PaymentSource, PaymentTarget> {
    }

    @Mapper(config = SameTypes.class, mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface SameTypesMapper {
        PaymentTarget map(PaymentSource source);

        @InheritConfiguration(name = "template")
        PaymentTarget named(PaymentSource source);
    }

    @MapperConfig(config = GenericConfig.class)
    public interface RawParent extends GenericConfig<PaymentSource, PaymentTarget> {
    }

    @Mapper(config = RawParent.class, mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface RawParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = BoundedConfig.class)
    public interface DetailedConfig extends BoundedConfig<DetailedSource, DetailedTarget> {
    }

    @Mapper(config = DetailedConfig.class)
    public interface ExplicitMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = DetailedConfig.class)
    public interface CompetingConfig {
        @Mapping(target = "paymentId", constant = "alternative")
        PaymentTarget alternative(PaymentSource source);
    }

    @Mapper(config = CompetingConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface NamedRawPrototypeMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = DetailedConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG)
    public interface AutomaticMapper {
        PaymentTarget map(PaymentSource source);

        DetailedTarget mapDetailed(DetailedSource source);

        PaymentSource reverse(PaymentTarget target);

        DetailedSource reverseDetailed(DetailedTarget target);
    }

    @MapperConfig(config = BoundedConfig.class)
    public interface DetailedOverride extends BoundedConfig<DetailedSource, DetailedTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "specialized")
        DetailedTarget template(DetailedSource source);
    }

    @Mapper(config = DetailedOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DetailedOverrideMapper {
        DetailedTarget map(DetailedSource source);

        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = DetailedOverride.class)
    public interface NamedOverrideMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig
    public interface OverloadedConfig<S extends PaymentSource> extends BoundedConfig<S, PaymentTarget> {
        @Mapping(target = "paymentId", constant = "merchant")
        PaymentTarget template(Merchant source);
    }

    @MapperConfig(config = OverloadedConfig.class)
    public interface OverloadedOverride extends OverloadedConfig<DetailedSource> {
        @Override
        @Mapping(target = "paymentId", constant = "specialized")
        PaymentTarget template(DetailedSource source);
    }

    @Mapper(config = OverloadedOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface OverloadedMapper {
        PaymentTarget map(DetailedSource source);

        PaymentTarget map(PaymentSource source);

        PaymentTarget map(Merchant source);
    }

    @MapperConfig(config = BoundedConfig.class)
    public interface IntermediateOverride<S extends PaymentSource, T extends PaymentTarget>
        extends BoundedConfig<S, T> {
        @Override
        @Mapping(target = "paymentId", constant = "intermediate")
        T template(S source);
    }

    @MapperConfig(config = IntermediateOverride.class)
    public interface FinalOverride extends IntermediateOverride<DetailedSource, DetailedTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "final")
        DetailedTarget template(DetailedSource source);
    }

    @Mapper(config = FinalOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface MultipleOverridesMapper {
        PaymentTarget map(PaymentSource source);

        DetailedTarget map(DetailedSource source);
    }

    public static class CardSource extends DetailedSource {
    }

    public static class CardTarget extends DetailedTarget {
    }

    @Mapper(config = DetailedOverride.class)
    public interface AssignableOverrideMapper {
        @InheritConfiguration(name = "template")
        CardTarget map(CardSource source);

        @InheritConfiguration(name = "template")
        PaymentTarget toBase(DetailedSource source);

        @InheritConfiguration(name = "template")
        DetailedTarget fromBase(PaymentSource source);
    }

    @MapperConfig
    public interface JavaOverride extends BoundedConfig<DetailedSource, DetailedTarget> {
        @Override
        @Mapping(target = "description", source = "id")
        DetailedTarget template(DetailedSource source);
    }

    @Mapper(config = JavaOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface JavaOverrideMapper {
        PaymentTarget map(PaymentSource source);

        DetailedTarget map(DetailedSource source);
    }

    @MapperConfig(config = BoundedConfig.class)
    public interface ReversibleOverride extends JavaOverride {
    }

    @Mapper(config = ReversibleOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_REVERSE_FROM_CONFIG)
    public interface InverseOverrideMapper {
        PaymentSource reverse(PaymentTarget target);

        DetailedSource reverseDetailed(DetailedTarget target);
    }

    @Mapper(config = ReversibleOverride.class)
    public interface NamedInverseOverrideMapper {
        @InheritInverseConfiguration(name = "template")
        PaymentSource reverse(PaymentTarget target);

        @InheritInverseConfiguration(name = "template")
        DetailedSource reverseDetailed(DetailedTarget target);
    }

    @MapperConfig
    public interface MerchantConfig extends GenericConfig<Merchant, PaymentTarget> {
    }

    @MapperConfig(config = MerchantConfig.class)
    public interface DifferentTypes extends GenericConfig<PaymentSource, PaymentTarget> {
    }

    @Mapper(config = DifferentTypes.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DifferentTypesMapper {
        PaymentTarget payment(PaymentSource source);

        PaymentTarget merchant(Merchant source);
    }

    @MapperConfig(config = MerchantConfig.class)
    public interface PaymentOverride extends GenericConfig<PaymentSource, PaymentTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "override")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = PaymentOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DifferentTypesOverrideMapper {
        PaymentTarget payment(PaymentSource source);

        PaymentTarget merchant(Merchant source);
    }

    @MapperConfig(config = PaymentOverride.class)
    public interface MerchantFirst extends GenericConfig<Merchant, PaymentTarget> {
    }

    @Mapper(config = MerchantFirst.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface MerchantFirstMapper {
        PaymentTarget payment(PaymentSource source);

        PaymentTarget merchant(Merchant source);
    }

    @MapperConfig(config = PaymentConfig.class)
    public interface SameViewOverride extends GenericConfig<PaymentSource, PaymentTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "override")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = SameViewOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface SameViewOverrideMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = SameViewOverride.class)
    public interface BaseFirst extends GenericConfig<PaymentSource, PaymentTarget> {
    }

    @Mapper(config = BaseFirst.class, mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface BaseFirstMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = PaymentConfig.class)
    public interface DefaultOverride extends GenericConfig<PaymentSource, PaymentTarget> {
        @Override
        default PaymentTarget template(PaymentSource source) {
            return null;
        }
    }

    @Mapper(config = DefaultOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DefaultOverrideMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = GenericConfig.class)
    public interface DefaultOverrideWithRawParent extends DefaultOverride {
    }

    @Mapper(config = DefaultOverrideWithRawParent.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface RawParentWithDefaultMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = DefaultOverride.class)
    public interface BaseBeforeDefault extends GenericConfig<PaymentSource, PaymentTarget> {
    }

    @Mapper(config = BaseBeforeDefault.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface BaseBeforeDefaultMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = PaymentConfig.class)
    public interface CovariantOverride extends GenericConfig<PaymentSource, PaymentTarget> {
        @Override
        @Mapping(target = "paymentId", constant = "covariant")
        DetailedTarget template(PaymentSource source);
    }

    @Mapper(config = CovariantOverride.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface CovariantMapper {
        DetailedTarget map(PaymentSource source);
    }

    @MapperConfig(config = PaymentConfig.class)
    public interface DifferentResult extends GenericConfig<PaymentSource, OtherTarget> {
    }

    @Mapper(config = DifferentResult.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DifferentResultMapper {
        PaymentTarget map(PaymentSource source);

        OtherTarget other(PaymentSource source);
    }

}
