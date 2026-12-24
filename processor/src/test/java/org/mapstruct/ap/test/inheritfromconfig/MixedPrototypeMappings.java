/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.AfterMapping;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ap.test.inheritfromconfig.shared.RootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@SuppressWarnings("VisibilityModifier")
public class MixedPrototypeMappings {

    @MapperConfig(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    public interface JavaParent {
        @Mapping(target = "paymentId", constant = "java-parent")
        PaymentTarget javaTemplate(PaymentSource source);
    }

    @MapperConfig(config = RootConfig.class)
    public interface MixedConfig extends JavaParent {
    }

    @Mapper(config = MixedConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface MixedMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget fromRoot(PaymentSource source);

        @InheritConfiguration(name = "javaTemplate")
        PaymentTarget fromJavaParent(PaymentSource source);
    }

    @MapperConfig(config = RootConfig.class, nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    public interface JavaConfigWithParent extends JavaParent {
    }

    @MapperConfig
    public interface JavaOnlyChild extends JavaConfigWithParent {
    }

    @Mapper(config = JavaOnlyChild.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface JavaOnlyMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = RootConfig.class)
    public interface SameNameConfig {
        @Mapping(target = "paymentId", constant = "child")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = SameNameConfig.class)
    public interface NoInheritanceMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = RootConfig.class)
    public interface DetailedConfig {
        @InheritConfiguration(name = "template")
        @Mapping(target = "description", constant = "detail")
        PaymentTarget detailed(PaymentSource source);
    }

    @Mapper(config = DetailedConfig.class)
    public interface TwoStepMapper {
        @InheritConfiguration(name = "detailed")
        PaymentTarget map(PaymentSource source);
    }

    public static class Detail {
        public String description;
    }

    @MapperConfig(mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface MultiSourceConfig {
        @Mapping(target = "paymentId", source = "source.id")
        @Mapping(target = "description", source = "detail.description")
        PaymentTarget multiSourceTemplate(PaymentSource source, Detail detail);
    }

    @MapperConfig(config = MultiSourceConfig.class)
    public interface MultiSourceChild {
    }

    @Mapper(config = MultiSourceChild.class)
    public interface MultiSourceMapper {
        PaymentTarget map(PaymentSource source, Detail detail);
    }

    public interface Hooks {

        @AfterMapping
        default void afterMapping(@MappingTarget PaymentTarget target) {
            setDescription( target );
        }

        static void setDescription(PaymentTarget target) {
            target.description = "hook";
        }
    }

    @MapperConfig
    public interface HooksConfig extends Hooks {
    }

    @MapperConfig(config = HooksConfig.class)
    public interface HooksChild {
    }

    @Mapper(config = HooksChild.class)
    public interface ConfigOnlyMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = HooksChild.class)
    public interface ExtendingMapper extends Hooks {
        PaymentTarget map(PaymentSource source);
    }

}
