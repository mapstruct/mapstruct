/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@SuppressWarnings("VisibilityModifier")
public class ChainedPaymentMappings {

    public static class Currency {
        public String value;
    }

    public static class CurrencyDto {
        public String value;
    }

    public static class Amount {
        public String value;
    }

    public static class AmountDto {
        public String value;
    }

    public static class Note {
        public String value;
    }

    public static class NoteDto {
        public String value;
    }

    public static class Detail {
        public String value;
    }

    public static class DetailDto {
        public String value;
    }

    public static class Payment {
        public String id;
        public String paymentId;
        public Currency currency;
        public Amount amount;
        public Note note;
        public Detail detail;
        public List<String> tags;
    }

    public static class PaymentDto {
        public String paymentId;
        public CurrencyDto currency;
        public AmountDto amount;
        public NoteDto note;
        public DetailDto detail;
        public String label;

        private List<String> tags = new ArrayList<>();
        private int adderCalls;

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public void addTag(String tag) {
            tags.add( tag );
            adderCalls++;
        }

        public int adderCalls() {
            return adderCalls;
        }
    }

    public static class CurrencyMapper {
        public CurrencyDto map(Currency source) {
            CurrencyDto target = new CurrencyDto();
            target.value = "currency:" + source.value;
            return target;
        }
    }

    public static class AmountMapper {
        public AmountDto map(Amount source) {
            AmountDto target = new AmountDto();
            target.value = "amount:" + source.value;
            return target;
        }
    }

    public static class NoteMapper {
        public NoteDto map(Note source) {
            NoteDto target = new NoteDto();
            target.value = "note:" + source.value;
            return target;
        }
    }

    @MapperConfig(
        uses = CurrencyMapper.class,
        imports = { Locale.class, Objects.class },
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        disableSubMappingMethodsGeneration = true,
        suppressTimestampInGenerated = true
    )
    public interface CommonConfig {
        @Mapping(target = "paymentId", source = "id")
        PaymentDto template(Payment source);
    }

    @MapperConfig(
        config = CommonConfig.class,
        uses = { AmountMapper.class, CurrencyMapper.class },
        imports = Objects.class,
        disableSubMappingMethodsGeneration = false
    )
    public interface PaymentConfig {
    }

    @MapperConfig(
        config = PaymentConfig.class,
        uses = {},
        imports = {},
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED
    )
    public interface ApiConfig {
    }

    @Mapper(config = ApiConfig.class, uses = NoteMapper.class, imports = Optional.class)
    public interface PaymentMapper {
        @InheritConfiguration(name = "template")
        @Mapping(
            target = "label",
            expression = "java( Objects.toString( Optional.of( Locale.ENGLISH ).get().getLanguage() ) )"
        )
        PaymentDto map(Payment source);
    }

    @Mapper(
        uses = { NoteMapper.class, AmountMapper.class, CurrencyMapper.class },
        imports = { Optional.class, Locale.class, Objects.class },
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        suppressTimestampInGenerated = true
    )
    public interface FlatMapper {
        @Mapping(target = "paymentId", source = "id")
        @Mapping(
            target = "label",
            expression = "java( Objects.toString( Optional.of( Locale.ENGLISH ).get().getLanguage() ) )"
        )
        PaymentDto map(Payment source);
    }

}
