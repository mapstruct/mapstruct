/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3424;

import jakarta.xml.bind.JAXBElement;
import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.WithJakartaJaxb;

import static org.assertj.core.api.Assertions.assertThat;

@IssueKey("3424")
@WithJakartaJaxb
@WithClasses({ ObjectResultMapper.class, XmlResultFactory.class })
class Issue3424Test {

    @ProcessorTest
    void leavesObjectResultUnwrapped() {
        Object value = new Object();
        ObjectResultMapper.Source source = new ObjectResultMapper.Source();
        source.setResult( value );

        ObjectResultMapper.Target target = ObjectResultMapper.INSTANCE.map( source );

        assertThat( target.getResult() ).isSameAs( value );
    }

    @ProcessorTest
    void preservesExplicitXmlWrapping() {
        Object value = new Object();
        ObjectResultMapper.Source source = new ObjectResultMapper.Source();
        source.setResult( value );

        ObjectResultMapper mapper = ObjectResultMapper.INSTANCE;
        assertThat( mapper.mapQualified( source ).getResult() ).isInstanceOfSatisfying( JAXBElement.class,
            wrapped -> assertThat( wrapped.getValue() ).isSameAs( value ) );
        assertThat( mapper.mapWithMappingMethod( source ).getResult() ).isInstanceOfSatisfying( JAXBElement.class,
            wrapped -> assertThat( wrapped.getValue() ).isSameAs( value ) );
        assertThat( mapper.mapReference( source ).getResult() ).isInstanceOfSatisfying( JAXBElement.class,
            wrapped -> assertThat( wrapped.getValue() ).isSameAs( value ) );
        assertThat( mapper.mapTyped( source ).getResult().getValue() ).isSameAs( value );
        assertThat( mapper.mapWithResultType( source ).getResult() )
            .isInstanceOfSatisfying( XmlResultFactory.ResultElement.class,
                wrapped -> assertThat( wrapped.getValue() ).isSameAs( value ) );
    }
}
