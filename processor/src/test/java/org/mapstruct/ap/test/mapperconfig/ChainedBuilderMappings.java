/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;

@SuppressWarnings("VisibilityModifier")
public class ChainedBuilderMappings {

    public static class Source {
        public String value;
    }

    public static class Target {

        public final String value;
        public final String buildMethod;

        private Target(String value, String buildMethod) {
            this.value = value;
            this.buildMethod = buildMethod;
        }

        public static TargetBuilder builder() {
            return new TargetBuilder();
        }
    }

    public static class TargetBuilder {

        private String value;

        public TargetBuilder value(String value) {
            this.value = value;
            return this;
        }

        public Target build() {
            return new Target( value, "build" );
        }

        public Target finish() {
            return new Target( value, "finish" );
        }
    }

    @MapperConfig(builder = @Builder(buildMethod = "finish"))
    public interface Parent {
    }

    @MapperConfig(config = Parent.class)
    public interface Child {
    }

    @MapperConfig(config = Parent.class, builder = @Builder(disableBuilder = false))
    public interface OverrideConfig {
    }

    @Mapper(config = Child.class)
    public interface InheritedMapper {
        Target map(Source source);
    }

    @Mapper(config = OverrideConfig.class)
    public interface OverrideMapper {
        Target map(Source source);
    }

}
