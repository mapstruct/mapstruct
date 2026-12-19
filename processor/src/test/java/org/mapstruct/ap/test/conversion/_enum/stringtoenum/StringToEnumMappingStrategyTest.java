/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import java.util.Arrays;
import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;
import org.mapstruct.ap.testutil.compilation.annotation.ProcessorOption;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("4004")
@WithClasses({
    Fruit.class,
    FruitType.class,
    FruitDefinition.class
})
public class StringToEnumMappingStrategyTest {

    @ProcessorTest
    @WithClasses(DefaultFruitMapper.class)
    public void shouldAllowStringToEnumConversionByDefault() {
        Fruit fruit = new Fruit();
        fruit.setFruitType( "APPLE" );
        fruit.setFruitTypes( Arrays.asList( "PEACH", "CHERRY" ) );

        FruitDefinition definition = DefaultFruitMapper.INSTANCE.fromFruit( fruit );

        assertThat( definition.getFruitType() ).isEqualTo( FruitType.APPLE );
        assertThat( definition.getFruitTypes() ).containsExactly( FruitType.PEACH, FruitType.CHERRY );
    }

    @ProcessorTest
    @WithClasses(DisallowedStringToEnumMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = DisallowedStringToEnumMapper.class,
                kind = Kind.ERROR,
                line = 14,
                message = "Can't map property \"String fruitType\" to \"FruitType fruitType\". "
                    + "Consider to declare/implement a mapping method: \"FruitType map(String value)\"."
            ),
            @Diagnostic(
                type = DisallowedStringToEnumMapper.class,
                kind = Kind.ERROR,
                line = 14,
                message = "Can't map property \"List<String> fruitTypes\" to \"List<FruitType> fruitTypes\". "
                    + "Consider to declare/implement a mapping method: \"List<FruitType> map(List<String> value)\"."
            )
        }
    )
    public void shouldDisallowStringToEnumConversionOnMapper() {
    }

    @ProcessorTest
    @WithClasses(DefaultFruitMapper.class)
    @ProcessorOption(name = "mapstruct.stringToEnumMappingStrategy", value = "DISALLOW_MAPPING")
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = DefaultFruitMapper.class,
                kind = Kind.ERROR,
                line = 16,
                message = "Can't map property \"String fruitType\" to \"FruitType fruitType\". "
                    + "Consider to declare/implement a mapping method: \"FruitType map(String value)\"."
            ),
            @Diagnostic(
                type = DefaultFruitMapper.class,
                kind = Kind.ERROR,
                line = 16,
                message = "Can't map property \"List<String> fruitTypes\" to \"List<FruitType> fruitTypes\". "
                    + "Consider to declare/implement a mapping method: \"List<FruitType> map(List<String> value)\"."
            )
        }
    )
    public void shouldDisallowStringToEnumConversionViaProcessorOption() {
    }

    @ProcessorTest
    @WithClasses({ DisallowedStringToEnumConfig.class, OverrideToAllowMapper.class })
    @ProcessorOption(name = "mapstruct.stringToEnumMappingStrategy", value = "DISALLOW_MAPPING")
    public void shouldAllowMapperToOverrideProcessorOptionAndConfig() {
        Fruit fruit = new Fruit();
        fruit.setFruitType( "APPLE" );
        fruit.setFruitTypes( Arrays.asList( "PEACH" ) );

        FruitDefinition definition = OverrideToAllowMapper.INSTANCE.fromFruit( fruit );

        assertThat( definition.getFruitType() ).isEqualTo( FruitType.APPLE );
        assertThat( definition.getFruitTypes() ).containsExactly( FruitType.PEACH );
    }

    @ProcessorTest
    @WithClasses({ DisallowedStringToEnumConfig.class, DisallowedViaConfigMapper.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = DisallowedViaConfigMapper.class,
                kind = Kind.ERROR,
                line = 13,
                message = "Can't map property \"String fruitType\" to \"FruitType fruitType\". "
                    + "Consider to declare/implement a mapping method: \"FruitType map(String value)\"."
            ),
            @Diagnostic(
                type = DisallowedViaConfigMapper.class,
                kind = Kind.ERROR,
                line = 13,
                message = "Can't map property \"List<String> fruitTypes\" to \"List<FruitType> fruitTypes\". "
                    + "Consider to declare/implement a mapping method: \"List<FruitType> map(List<String> value)\"."
            )
        }
    )
    public void shouldDisallowStringToEnumConversionViaMapperConfig() {
    }

    @ProcessorTest
    @WithClasses(CustomMethodDisallowedMapper.class)
    public void shouldAllowExplicitMappingMethodWhenDisallowed() {
        Fruit fruit = new Fruit();
        fruit.setFruitType( "BANANA" );
        fruit.setFruitTypes( Arrays.asList( "APPLE", "MANGO" ) );

        FruitDefinition definition = CustomMethodDisallowedMapper.INSTANCE.fromFruit( fruit );

        assertThat( definition.getFruitType() ).isEqualTo( FruitType.UNKNOWN );
        assertThat( definition.getFruitTypes() ).containsExactly( FruitType.APPLE, FruitType.UNKNOWN );
    }

    @ProcessorTest
    @WithClasses(EnumToStringAllowedMapper.class)
    public void shouldStillAllowEnumToStringWhenStringToEnumDisallowed() {
        FruitDefinition definition = new FruitDefinition();
        definition.setFruitType( FruitType.CHERRY );
        definition.setFruitTypes( Arrays.asList( FruitType.APPLE, FruitType.PEACH ) );

        Fruit fruit = EnumToStringAllowedMapper.INSTANCE.toFruit( definition );

        assertThat( fruit.getFruitType() ).isEqualTo( "CHERRY" );
        assertThat( fruit.getFruitTypes() ).containsExactly( "APPLE", "PEACH" );
    }
}
