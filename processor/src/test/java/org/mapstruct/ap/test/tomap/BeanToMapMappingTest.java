/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * @author Chinmay Jha
 */
@IssueKey("2504")
@WithClasses(Customer.class)
class BeanToMapMappingTest {

    private static final LocalDate BIRTHDAY = LocalDate.of( 1990, 2, 28 );
    private static final List<String> TAGS = Arrays.asList( "new", "vip" );
    private static final Customer.Address ADDRESS = new Customer.Address( "Main Street 1", "Zurich" );
    private static final Customer CUSTOMER = new Customer( "Ann", 35, BIRTHDAY, TAGS, ADDRESS );

    @ProcessorTest
    @WithClasses(BeanToMapImplicitMapper.class)
    void mapsAllPropertiesInTheirOrder() {
        assertThat( BeanToMapImplicitMapper.INSTANCE.toMap( null ) ).isNull();
        assertThat( BeanToMapImplicitMapper.INSTANCE.toMap( CUSTOMER ) ).containsExactly(
            entry( "name", "Ann" ),
            entry( "age", 35 ),
            entry( "birthday", BIRTHDAY ),
            entry( "tags", TAGS ),
            entry( "address", ADDRESS )
        );
        assertThat( BeanToMapImplicitMapper.INSTANCE.toSortedMap( CUSTOMER ).keySet() )
            .containsExactly( "address", "age", "birthday", "name", "tags" );
        assertThat( BeanToMapImplicitMapper.INSTANCE.toOptionalMap( Optional.empty() ) ).isEmpty();
        assertThat( BeanToMapImplicitMapper.INSTANCE.toOptionalMap( Optional.of( CUSTOMER ) ) )
            .hasValueSatisfying( map -> assertThat( map ).containsEntry( "name", "Ann" ).hasSize( 5 ) );
    }

    @ProcessorTest
    @WithClasses(BeanToMapConversionMapper.class)
    void mapsToPropertiesOfCustomMapType() {
        BeanToMapConversionMapper.NamedMap<String, Object> map =
            BeanToMapConversionMapper.INSTANCE.toNamedMap( CUSTOMER );

        assertThat( map.getName() ).isEqualTo( "Ann" );
        assertThat( map ).isEmpty();

        BeanToMapConversionMapper.INSTANCE.updateNamedMap( new Customer( "Bob", 40, null, null, null ), map );
        assertThat( map.getName() ).isEqualTo( "Bob" );
        assertThat( map ).isEmpty();
    }

    @ProcessorTest
    @WithClasses(BeanToMapConversionMapper.class)
    void convertsPropertiesToTheValueType() {
        assertThat( BeanToMapConversionMapper.INSTANCE.toStringMap( CUSTOMER ) ).containsOnly(
            entry( "name", "Ann" ),
            entry( "age", "35" ),
            entry( "birthday", "28.02.1990" ),
            entry( "tags", "new,vip" ),
            entry( "address", "Main Street 1 Zurich" )
        );
    }

    @ProcessorTest
    @WithClasses(BeanToMapNestedMapper.class)
    void mapsNestedBeansWithMappingMethodOfMapper() {
        Map<String, Object> address = new HashMap<>();
        address.put( "street", "Main Street 1" );
        address.put( "city", "Zurich" );

        assertThat( BeanToMapNestedMapper.INSTANCE.toMap( CUSTOMER ) )
            .containsEntry( "address", address )
            .containsEntry( "tags", TAGS );
    }

    @ProcessorTest
    @WithClasses(BeanToMapDefinedMapper.class)
    void appliesDefinedMappings() {
        assertThat( BeanToMapDefinedMapper.INSTANCE.toMap( CUSTOMER ) ).containsOnly(
            entry( "fullName", "Ann" ),
            entry( "address.city", "Zurich" ),
            entry( "type", "person" ),
            entry( "adult", true ),
            entry( "age", 35 ),
            entry( "birthday", BIRTHDAY )
        );
        assertThat( BeanToMapDefinedMapper.INSTANCE.toFlatMap( CUSTOMER ) ).containsOnly(
            entry( "name", "Ann" ),
            entry( "age", 35 ),
            entry( "street", "Main Street 1" ),
            entry( "city", "Zurich" )
        );
        assertThat( BeanToMapDefinedMapper.INSTANCE.toNameMap( CUSTOMER ) )
            .containsOnly( entry( "full name", "Ann" ) );
        assertThat( BeanToMapDefinedMapper.INSTANCE.toSortedMap( CUSTOMER ).keySet() )
            .containsExactly( "address", "birthday", "name", "tags", "years" );
    }

    @ProcessorTest
    @WithClasses(BeanToMapNullValueMapper.class)
    void appliesNullValuePropertyMappingStrategy() {
        Customer customer = new Customer( null, 35, null, null, null );

        assertThat( BeanToMapNullValueMapper.INSTANCE.setToNull( customer ) ).containsOnly(
            entry( "name", null ),
            entry( "age", "35" ),
            entry( "birthday", null ),
            entry( "tags", null )
        );
        assertThat( BeanToMapNullValueMapper.INSTANCE.ignore( customer ) )
            .containsOnly( entry( "age", "35" ) );
        assertThat( BeanToMapNullValueMapper.INSTANCE.setToDefault( customer ) ).containsOnly(
            entry( "name", "unknown" ),
            entry( "age", "35" ),
            entry( "birthday", "" ),
            entry( "tags", "" )
        );
    }

    @ProcessorTest
    @WithClasses(BeanToMapUpdateMapper.class)
    void updatesExistingMap() {
        Customer.Address address = new Customer.Address( "Side Street 2", null );
        Map<String, Object> map = new HashMap<>();
        map.put( "city", "Zurich" );
        map.put( "country", "CH" );

        BeanToMapUpdateMapper.INSTANCE.updateIgnoringNull( address, map );
        assertThat( map ).containsOnly(
            entry( "street", "Side Street 2" ),
            entry( "city", "Zurich" ),
            entry( "country", "CH" )
        );

        BeanToMapUpdateMapper.INSTANCE.update( address, map );
        assertThat( map ).containsOnly(
            entry( "street", "Side Street 2" ),
            entry( "city", null ),
            entry( "country", "CH" )
        );
    }

    @ProcessorTest
    @WithClasses(BeanToMapUpdateMapper.class)
    void replacesCollectionsInExistingMap() {
        List<String> oldLabels = Arrays.asList( "old", "former" );
        Map<String, List<String>> map = new HashMap<>();
        map.put( "labels", oldLabels );

        BeanToMapUpdateMapper.INSTANCE.updateLabels( CUSTOMER, map );
        assertThat( map ).containsOnly( entry( "labels", TAGS ) );
        assertThat( oldLabels ).containsExactly( "old", "former" );

        BeanToMapUpdateMapper.INSTANCE.updateLabels( new Customer( null, 0, null, null, null ), map );
        assertThat( map ).containsOnly( entry( "labels", null ) );
    }

    @ProcessorTest
    @WithClasses(BeanToMapMultipleSourcesMapper.class)
    void mapsMultipleSources() {
        Customer.Address shipping = new Customer.Address( "Side Street 2", "Bern" );

        assertThat( BeanToMapMultipleSourcesMapper.INSTANCE.toMap( ADDRESS, shipping, "fragile" ) ).containsOnly(
            entry( "billingStreet", "Main Street 1" ),
            entry( "billingCity", "Zurich" ),
            entry( "street", "Side Street 2" ),
            entry( "city", "Bern" ),
            entry( "note", "fragile" )
        );
        assertThat( BeanToMapMultipleSourcesMapper.INSTANCE.toMapWithCityOfParameter( ADDRESS, "Bern" ) )
            .containsOnly( entry( "street", "Main Street 1" ), entry( "city", "Bern" ) );
    }

    @ProcessorTest
    @WithClasses(BeanToMapInverseMapper.class)
    void isInverseOfMapToBean() {
        Map<String, String> map = new HashMap<>();
        map.put( "user.name", "Ann" );
        map.put( "age", "35" );

        BeanToMapInverseMapper.User user = BeanToMapInverseMapper.INSTANCE.fromMap( map );
        assertThat( BeanToMapInverseMapper.INSTANCE.toMap( user ) ).isEqualTo( map );
    }

    @ProcessorTest
    @WithClasses(BeanToMapWithFactoryMapper.class)
    void usesObjectFactoryAndAfterMapping() {
        assertThat( BeanToMapWithFactoryMapper.INSTANCE.toMap( ADDRESS ) ).containsExactly(
            entry( "city", "Zurich" ),
            entry( "label", "Main Street 1, Zurich" ),
            entry( "street", "Main Street 1" )
        );
    }

    @ProcessorTest
    @WithClasses(BeanToMapSubclassMapper.class)
    void fillsResultTypeNextToSubclassMapping() {
        assertThat( BeanToMapSubclassMapper.INSTANCE.toMap( new BeanToMapSubclassMapper.Contact( "Ann" ) ) )
            .containsOnly( entry( "name", "Ann" ) );
        assertThat( BeanToMapSubclassMapper.INSTANCE.toMap( new BeanToMapSubclassMapper.Company( "Acme" ) ) )
            .isInstanceOfSatisfying(
                BeanToMapSubclassMapper.CompanyMap.class,
                map -> assertThat( map.getName() ).isEqualTo( "Acme" )
            );
    }

    @ProcessorTest
    @WithClasses(ErroneousBeanToMapUnknownIgnoredPropertyMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = ErroneousBeanToMapUnknownIgnoredPropertyMapper.class,
            kind = javax.tools.Diagnostic.Kind.ERROR,
            line = 19,
            message = "Unknown property \"adress\" in result type Map<String,Object>. Did you mean \"address\"?"
        )
    )
    void reportsUnknownIgnoredProperty() {
    }

    @ProcessorTest
    @WithClasses(ErroneousBeanToMapNestedTargetMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = ErroneousBeanToMapNestedTargetMapper.class,
            kind = javax.tools.Diagnostic.Kind.ERROR,
            line = 19,
            message = "Nested target \"address.town\" is not supported in Map<String,Object>. " +
                "If the dot is part of the key, it has to be escaped with a backslash."
        )
    )
    void reportsNestedTarget() {
    }

    @ProcessorTest
    @WithClasses(ErroneousBeanToMapAmbiguousSourcesMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(
                type = ErroneousBeanToMapAmbiguousSourcesMapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 18,
                message = "Several possible source properties for target property \"street\"."
            ),
            @Diagnostic(
                type = ErroneousBeanToMapAmbiguousSourcesMapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 18,
                message = "Several possible source properties for target property \"city\"."
            ),
            @Diagnostic(
                type = ErroneousBeanToMapAmbiguousSourcesMapper.class,
                kind = javax.tools.Diagnostic.Kind.ERROR,
                line = 20,
                message = "Several possible source properties for target property \"city\"."
            )
        }
    )
    void reportsAmbiguousSources() {
    }

    @ProcessorTest
    @WithClasses(ErroneousStringToMapMapper.class)
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = @Diagnostic(
            type = ErroneousStringToMapMapper.class,
            kind = javax.tools.Diagnostic.Kind.ERROR,
            line = 18,
            message = "The return type Map<String,Object> is an abstract class or interface. " +
                "Provide a non abstract / non interface result type or a factory method."
        )
    )
    void doesNotMapPropertiesOfJavaTypes() {
    }
}
