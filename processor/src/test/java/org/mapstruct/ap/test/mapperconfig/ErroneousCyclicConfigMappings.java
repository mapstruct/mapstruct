/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ErroneousCyclicConfigMappings {

    @MapperConfig(config = Self.class)
    public interface Self {
    }

    @MapperConfig(config = Second.class)
    public interface First {
    }

    @MapperConfig(config = First.class)
    public interface Second {
    }

    @MapperConfig(config = Second.class)
    public interface Entry {
    }

    @Mapper(config = Self.class)
    public interface SelfCycleMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = First.class)
    public interface IndirectCycleMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = Entry.class)
    public interface EntryMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper
    public interface IndependentMapper {
        PaymentTarget map(PaymentSource source);
    }

}
