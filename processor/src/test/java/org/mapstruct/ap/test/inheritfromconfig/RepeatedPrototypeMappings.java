/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class RepeatedPrototypeMappings {

    @MapperConfig
    public interface Root {
        @Mapping(target = "paymentId", source = "id")
        PaymentTarget template(PaymentSource source);
    }

    @MapperConfig(config = Root.class)
    public interface BothRoutes extends Root {
    }

    @Mapper(config = BothRoutes.class, mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface BothRoutesMapper {
        PaymentTarget map(PaymentSource source);

        @InheritConfiguration(name = "template")
        PaymentTarget named(PaymentSource source);
    }

    public interface Left extends Root {
    }

    public interface Right extends Root {
    }

    @MapperConfig(config = Root.class)
    public interface Diamond extends Left, Right {
    }

    @Mapper(config = Diamond.class, mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface DiamondMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(config = Root.class)
    public interface OverridingConfig extends Root {
        @Override
        @Mapping(target = "paymentId", constant = "override")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = OverridingConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface OverridingMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig(
        config = Descendant.class,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT
    )
    public interface Ancestor {
        @Mapping(target = "paymentId", source = "id")
        PaymentTarget template(PaymentSource source);
    }

    @MapperConfig(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    public interface Descendant extends Ancestor {
        @Override
        @Mapping(target = "paymentId", constant = "descendant")
        PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = Ancestor.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface ReverseHierarchyMapper {
        PaymentTarget map(PaymentSource source);
    }

    @MapperConfig
    public abstract static class ClassRoot {

        @Mapping(target = "paymentId", source = "id")
        public abstract PaymentTarget template(PaymentSource source);
    }

    @MapperConfig(config = ClassRoot.class)
    public abstract static class ClassChild extends ClassRoot {
        @Override
        @Mapping(target = "paymentId", constant = "class")
        public abstract PaymentTarget template(PaymentSource source);
    }

    @Mapper(config = ClassChild.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface ClassConfigMapper {
        PaymentTarget map(PaymentSource source);
    }

    public static class TemplateBase {
        public PaymentTarget template(PaymentSource source) {
            return new PaymentTarget();
        }
    }

    @MapperConfig
    public interface RootAlias extends Root {
    }

    @MapperConfig(config = RootAlias.class)
    public abstract static class InheritedImplementation extends TemplateBase implements Root {
    }

    @Mapper(config = InheritedImplementation.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    public interface InheritedImplementationMapper {
        PaymentTarget map(PaymentSource source);
    }

}
