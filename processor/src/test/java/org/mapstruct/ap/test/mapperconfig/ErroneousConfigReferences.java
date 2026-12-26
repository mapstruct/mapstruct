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

public class ErroneousConfigReferences {

    @MapperConfig(config = String.class)
    public interface UnannotatedParent {
    }

    @MapperConfig(config = Void.class)
    public interface BoxedVoidParent {
    }

    @MapperConfig(config = int.class)
    public interface PrimitiveParent {
    }

    @MapperConfig(config = String[].class)
    public interface ArrayParent {
    }

    @MapperConfig(config = IndependentMapper.class)
    public interface MapperParent {
    }

    @Mapper(config = UnannotatedParent.class)
    public interface UnannotatedParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = BoxedVoidParent.class)
    public interface BoxedVoidParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = PrimitiveParent.class)
    public interface PrimitiveParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = ArrayParent.class)
    public interface ArrayParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = MapperParent.class)
    public interface MapperParentMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = String.class)
    public interface InvalidDirectConfigMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper
    public interface IndependentMapper {
        PaymentTarget map(PaymentSource source);
    }

}
