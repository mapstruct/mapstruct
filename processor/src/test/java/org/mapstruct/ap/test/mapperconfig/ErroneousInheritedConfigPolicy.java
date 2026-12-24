/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@SuppressWarnings("VisibilityModifier")
public class ErroneousInheritedConfigPolicy {

    @MapperConfig(unmappedTargetPolicy = ReportingPolicy.ERROR)
    public interface RootConfig {
    }

    @MapperConfig(config = RootConfig.class)
    public interface ChildConfig {
    }

    public static class IncompleteTarget extends PaymentTarget {
        public String missing;
    }

    @Mapper(config = ChildConfig.class)
    public interface PaymentMapper {
        IncompleteTarget map(PaymentSource source);
    }

    @MapperConfig(config = ChildConfig.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
    public interface IgnoringConfig {
    }

    @Mapper(config = IgnoringConfig.class)
    public interface IgnoringMapper {
        IncompleteTarget map(PaymentSource source);
    }

    @Mapper(config = IgnoringConfig.class, unmappedTargetPolicy = ReportingPolicy.WARN)
    public interface WarningMapper {
        IncompleteTarget map(PaymentSource source);
    }

    @Mapper(config = ChildConfig.class)
    public interface MethodOverrideMapper {
        @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
        IncompleteTarget map(PaymentSource source);
    }

}
