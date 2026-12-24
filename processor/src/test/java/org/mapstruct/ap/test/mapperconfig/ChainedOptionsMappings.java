/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.ClassAccessibility;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentRootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ChainedOptionsMappings {

    @MapperConfig(config = PaymentRootConfig.class, accessibility = ClassAccessibility.PACKAGE_PRIVATE)
    public interface Child {
    }

    @MapperConfig(config = Child.class)
    public interface Grandchild {
    }

    @MapperConfig(config = Child.class, nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    public interface OverriddenChild {
    }

    @MapperConfig(config = void.class)
    public interface NoParent {
    }

    @MapperConfig(config = UnusedCycle.class)
    public interface UnusedCycle {
    }

    @Mapper(config = Grandchild.class)
    public interface InheritedMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = OverriddenChild.class)
    public interface ChildOverrideMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = Grandchild.class, nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    public interface LocalOverrideMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = NoParent.class)
    public interface NoParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(
        config = PaymentRootConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG
    )
    public interface AutomaticConfig {
    }

    @MapperConfig(config = AutomaticConfig.class, mappingInheritanceStrategy = MappingInheritanceStrategy.EXPLICIT)
    public interface ExplicitConfig {
    }

    @Mapper(config = AutomaticConfig.class)
    public interface AutomaticMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = ExplicitConfig.class)
    public interface ExplicitMapper {
        PaymentTarget map(PaymentSource source);
    }

}
