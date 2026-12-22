/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.annotatewith;

import org.mapstruct.AnnotateWith;
import org.mapstruct.AnnotateWith.Element;
import org.mapstruct.Mapper;

@Mapper
@AnnotateWith( value = CustomAnnotationWithParams.class, elements = {
    @Element( name = "stringParam", strings = "say \"hi\" to C:\\temp\\dir" ),
    @Element( name = "stringArray", strings = { "\\d+", "line1\nline2\ttab", "two  spaces" } ),
    @Element( name = "charParam", chars = '\'' ),
    @Element( name = "charArray", chars = { '\\', '\n' } )
} )
public interface SpecialCharactersMapper {

}
