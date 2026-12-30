/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3424;

import javax.xml.namespace.QName;

import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import org.mapstruct.Named;

public class XmlResultFactory {

    @XmlElementDecl(namespace = "urn:test", name = "result")
    public JAXBElement<Object> createResult(Object result) {
        return new JAXBElement<>( new QName( "urn:test", "result" ), Object.class, result );
    }

    @Named("wrap")
    @XmlElementDecl(namespace = "urn:test", name = "result")
    public JAXBElement<Object> wrapQualified(Object result) {
        return createResult( result );
    }

    @XmlElementDecl(namespace = "urn:test", name = "typedResult")
    public ResultElement createTypedResult(Object result) {
        return new ResultElement( result );
    }

    public static class ResultElement extends JAXBElement<Object> {

        ResultElement(Object result) {
            super( new QName( "urn:test", "typedResult" ), Object.class, result );
        }
    }
}
