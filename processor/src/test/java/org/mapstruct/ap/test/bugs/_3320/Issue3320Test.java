/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3320;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("3320")
@WithClasses(Issue3320Mapper.class)
class Issue3320Test {

    @ProcessorTest
    void shouldMapNestedSourceWhenNestedTargetHasConstant() {
        Issue3320Mapper.Target target = Issue3320Mapper.INSTANCE.map( createSource() );

        assertThat( target.getData() ).isNotNull();
        assertThat( target.getData().getType() ).isEqualTo( "cType" );
        assertThat( target.getData().getKind() ).isEqualTo( "TargetKind" );
    }

    @ProcessorTest
    void shouldMapNestedSourceWhenNestedTargetHasExpression() {
        Issue3320Mapper.Target target = Issue3320Mapper.INSTANCE.mapWithExpression( createSource() );

        assertThat( target.getData() ).isNotNull();
        assertThat( target.getData().getType() ).isEqualTo( "cType" );
        assertThat( target.getData().getKind() ).isEqualTo( "TargetKind" );
    }

    @ProcessorTest
    void shouldMapNestedSourceWhenNestedTargetIsIgnored() {
        Issue3320Mapper.Target target = Issue3320Mapper.INSTANCE.mapWithIgnore( createSource() );

        assertThat( target.getData() ).isNotNull();
        assertThat( target.getData().getType() ).isEqualTo( "cType" );
        assertThat( target.getData().getKind() ).isNull();
    }

    @ProcessorTest
    void shouldReturnNullDataWhenIntermediateSourceIsNull() {
        Issue3320Mapper.PojoA source = new Issue3320Mapper.PojoA();

        assertThat( Issue3320Mapper.INSTANCE.map( source ).getData() ).isNull();

        source.setB( new Issue3320Mapper.PojoB() );

        assertThat( Issue3320Mapper.INSTANCE.map( source ).getData() ).isNull();
    }

    private static Issue3320Mapper.PojoA createSource() {
        Issue3320Mapper.PojoC c = new Issue3320Mapper.PojoC();
        c.setType( "cType" );
        Issue3320Mapper.PojoB b = new Issue3320Mapper.PojoB();
        b.setType( "bType" );
        b.setC( c );
        Issue3320Mapper.PojoA a = new Issue3320Mapper.PojoA();
        a.setType( "aType" );
        a.setB( b );
        return a;
    }
}
