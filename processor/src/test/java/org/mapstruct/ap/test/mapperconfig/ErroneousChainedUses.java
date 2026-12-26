/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.ap.test.mapperconfig.ChainedPaymentMappings.Currency;
import org.mapstruct.ap.test.mapperconfig.ChainedPaymentMappings.CurrencyDto;
import org.mapstruct.ap.test.mapperconfig.ChainedPaymentMappings.CurrencyMapper;

@SuppressWarnings("VisibilityModifier")
public class ErroneousChainedUses {

    public static class Source {
        public Currency currency;
    }

    public static class Target {
        public CurrencyDto currency;
    }

    public static class AlternativeCurrencyMapper {
        public CurrencyDto map(Currency currency) {
            CurrencyDto target = new CurrencyDto();
            target.value = currency.value;
            return target;
        }
    }

    @MapperConfig(uses = CurrencyMapper.class)
    public interface Parent {
    }

    @MapperConfig(config = Parent.class, uses = AlternativeCurrencyMapper.class)
    public interface Child {
    }

    @Mapper(config = Child.class)
    public interface AmbiguousMapper {
        Target map(Source source);
    }

    @MapperConfig(config = ChainedPaymentMappings.CommonConfig.class)
    public interface NoSubMappingConfig {
    }

    @Mapper(config = NoSubMappingConfig.class)
    public interface NoSubMappingMapper {
        Source reverse(Target target);
    }

}
