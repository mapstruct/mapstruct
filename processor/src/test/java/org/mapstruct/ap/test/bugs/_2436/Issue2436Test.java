/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._2436;

import java.util.Optional;

import org.junit.jupiter.api.extension.RegisterExtension;
import org.mapstruct.ap.test.bugs._2436.Issue2436UpdateMapper.TargetWithChild;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.runner.GeneratedSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks how MapStruct applies defaults when a source parameter is null.
 */
@IssueKey("2436")
@WithClasses({
    Source1.class,
    Source2.class,
    Target.class,
    ConstructorTarget.class
})
class Issue2436Test {

    @RegisterExtension
    final GeneratedSource generatedSource = new GeneratedSource();

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void multiSourceWithFirstSourceNull() {
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        Target target = Issue2436Mapper.INSTANCE.map( null, source2 );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isEqualTo( "value2" );
        assertThat( target.getProperty3() ).isNull();
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void multiSourceWithSecondSourceNull() {
        Source1 source1 = new Source1();
        source1.setProperty1( "value1" );

        Target target = Issue2436Mapper.INSTANCE.map( source1, null );

        assertThat( target.getProperty1() ).isEqualTo( "value1" );
        assertThat( target.getProperty2() ).isEqualTo( "default2" );
        assertThat( target.getProperty3() ).isEqualTo( "value1" );
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void multiSourceWithPropertyNullKeepsPropertyLevelDefault() {
        Source1 source1 = new Source1();
        Source2 source2 = new Source2();

        Target target = Issue2436Mapper.INSTANCE.map( source1, source2 );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isEqualTo( "default2" );
        assertThat( target.getProperty3() ).isNull();
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void multiSourceWithValuesPresent() {
        Source1 source1 = new Source1();
        source1.setProperty1( "value1" );
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        Target target = Issue2436Mapper.INSTANCE.map( source1, source2 );

        assertThat( target.getProperty1() ).isEqualTo( "value1" );
        assertThat( target.getProperty2() ).isEqualTo( "value2" );
        assertThat( target.getProperty3() ).isEqualTo( "value1" );
    }

    @ProcessorTest
    @WithClasses(Issue2436ConstructorMapper.class)
    void constructorMultiSourceWithFirstSourceNull() {
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        ConstructorTarget target = Issue2436ConstructorMapper.INSTANCE.map( null, source2 );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isEqualTo( "value2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436ReturnDefaultMapper.class)
    void singleSourceReturnDefaultWithNullSource() {
        Target target = Issue2436ReturnDefaultMapper.INSTANCE.map( null );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isNull();
    }

    @ProcessorTest
    @WithClasses(Issue2436ConditionMapper.class)
    void conditionFalseDoesNotApplyDefault() {
        Source1 source1 = new Source1();
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        Target target = Issue2436ConditionMapper.INSTANCE.map( source1, source2 );

        assertThat( target.getProperty1() ).isNull();
        assertThat( target.getProperty2() ).isEqualTo( "value2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436ConditionMapper.class)
    void conditionTrueAppliesSourceValue() {
        Source1 source1 = new Source1();
        source1.setProperty1( "value1" );
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        Target target = Issue2436ConditionMapper.INSTANCE.map( source1, source2 );

        assertThat( target.getProperty1() ).isEqualTo( "value1" );
        assertThat( target.getProperty2() ).isEqualTo( "value2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436ConstructorMapper.class)
    void constructorMultiSourceWithSecondSourceNull() {
        Source1 source1 = new Source1();
        source1.setProperty1( "value1" );

        ConstructorTarget target = Issue2436ConstructorMapper.INSTANCE.map( source1, null );

        assertThat( target.getProperty1() ).isEqualTo( "value1" );
        assertThat( target.getProperty2() ).isEqualTo( "default2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436ConstructorReturnDefaultMapper.class)
    void singleSourceConstructorReturnDefaultWithNullSourceAppliesValueAndExpressionDefaults() {
        ConstructorTarget target = Issue2436ConstructorReturnDefaultMapper.INSTANCE.map( null );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isEqualTo( "default2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436OptionalMapper.class)
    void emptyOptionalSourceAppliesDefault() {
        Target target = Issue2436OptionalMapper.INSTANCE.map( Optional.empty() );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
    }

    @ProcessorTest
    @WithClasses(Issue2436UpdateMapper.class)
    void updateWithNullSourceAppliesDefault() {
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        Target target = new Target();
        target.setProperty1( "existing" );

        Issue2436UpdateMapper.INSTANCE.update( null, source2, target );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isEqualTo( "value2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436UpdateMapper.class)
    void updateWithAllSourcesNullKeepsExistingTargetValue() {
        Target target = new Target();
        target.setProperty1( "existing" );

        Issue2436UpdateMapper.INSTANCE.update( null, null, target );

        assertThat( target.getProperty1() ).isEqualTo( "existing" );
    }

    @ProcessorTest
    @WithClasses(Issue2436UpdateMapper.class)
    void updateWithSingleNullSourceAndReturnDefault() {
        Target target = new Target();
        target.setProperty1( "existing" );

        Issue2436UpdateMapper.INSTANCE.update( null, target );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
    }

    @ProcessorTest
    @WithClasses(Issue2436UpdateMapper.class)
    void nullSourcePreservesChildAndAppliesNameDefault() {
        TargetWithChild target = new TargetWithChild();
        Target child = new Target();
        child.setProperty1( "existing" );
        target.setChild( child );

        Issue2436UpdateMapper.INSTANCE.updateChildProperty( null, new Source2(), target );

        assertThat( target.getChild() ).isSameAs( child );
        assertThat( child.getProperty1() ).isEqualTo( "existing" );
        assertThat( target.getName() ).isEqualTo( "default" );
    }

    @ProcessorTest
    @WithClasses(Issue2436UpdateMapper.class)
    void nullSourceMappedDirectlyPreservesChild() {
        TargetWithChild target = new TargetWithChild();
        Target child = new Target();
        child.setProperty1( "existing" );
        target.setChild( child );

        Issue2436UpdateMapper.INSTANCE.updateChildParameter( null, target );

        assertThat( target.getChild() ).isSameAs( child );
        assertThat( child.getProperty1() ).isEqualTo( "existing" );
    }

    @ProcessorTest
    @IssueKey("3819")
    @WithClasses(Issue2436UpdateMapper.class)
    void updateWithNullParameterMappedDirectlyAppliesDefault() {
        Target target = new Target();
        target.setProperty1( "existing" );
        target.setProperty2( "unchanged" );

        Issue2436UpdateMapper.INSTANCE.updateParameter( null, target );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        assertThat( target.getProperty2() ).isEqualTo( "unchanged" );
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void nullSourceParameterMappedDirectlyAppliesDefault() {
        Target target = Issue2436Mapper.INSTANCE.mapParameter( new Source1(), null );

        assertThat( target.getProperty2() ).isEqualTo( "default2" );
        assertThat( target.getProperty3() ).isNull();
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void presentSourceParameterMappedDirectlyUsesConversion() {
        Source2 source2 = new Source2();
        source2.setProperty2( "value2" );

        Target target = Issue2436Mapper.INSTANCE.mapParameter( new Source1(), source2 );

        assertThat( target.getProperty2() ).isEqualTo( "mapped-value2" );
        assertThat( target.getProperty3() ).isEqualTo( "value2" );
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void constructorChecksDirectSourceParameterOnlyOnce() {
        ConstructorTarget target = Issue2436Mapper.INSTANCE.mapConstructorParameter( new Source1(), null );

        assertThat( target.getProperty1() ).isEqualTo( "default1" );
        generatedSource.forMapper( Issue2436Mapper.class ).content().containsOnlyOnce( "if ( details != null )" );
    }

    @ProcessorTest
    @WithClasses(Issue2436Mapper.class)
    void allSourcesNullReturnsNull() {
        Target target = Issue2436Mapper.INSTANCE.map( null, null );

        assertThat( target ).isNull();
    }
}
