/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

@SuppressWarnings("VisibilityModifier")
public class ErroneousChainedPolicies {

    public static class WideSource {
        public long number;
    }

    public static class NarrowTarget {
        public int number;
    }

    public static class SourceWithExtraProperty {
        public String value;
        public String extra;
    }

    public static class Target {
        public String value;
    }

    @MapperConfig(
        typeConversionPolicy = ReportingPolicy.ERROR,
        unmappedSourcePolicy = ReportingPolicy.ERROR
    )
    public interface Parent {
    }

    @MapperConfig(config = Parent.class)
    public interface Child {
    }

    @Mapper(config = Child.class)
    public interface StrictMapper {

        NarrowTarget narrow(WideSource source);

        Target map(SourceWithExtraProperty source);

        SourceWithExtraProperty reverse(Target target);
    }

}
