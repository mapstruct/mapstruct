/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3728;

import javax.tools.Diagnostic.Kind;

import org.mapstruct.ap.testutil.IssueKey;
import org.mapstruct.ap.testutil.ProcessorTest;
import org.mapstruct.ap.testutil.WithClasses;
import org.mapstruct.ap.testutil.compilation.annotation.CompilationResult;
import org.mapstruct.ap.testutil.compilation.annotation.Diagnostic;
import org.mapstruct.ap.testutil.compilation.annotation.ExpectedCompilationOutcome;

@IssueKey("3728")
class Issue3728Test {

    @ProcessorTest
    @WithClasses({ Bean.class, NestedBean.class, BeanDto.class, Issue3728Mapper.class })
    @ExpectedCompilationOutcome(
        value = CompilationResult.FAILED,
        diagnostics = {
            @Diagnostic(type = Issue3728Mapper.class,
                kind = Kind.ERROR,
                line = 16,
                message = "Unmapped source property: \"attr2.attr22\".")
        }
    )
    void shouldReportUnmappedNestedSourceProperty() {
    }

    @ProcessorTest
    @WithClasses({ Bean.class, NestedBean.class, BeanDto.class, Issue3728MapperIgnoringNested.class })
    void shouldNotReportIgnoredNestedSourceProperty() {
    }

    @ProcessorTest
    @WithClasses({ Bean.class, NestedBean.class, BeanDtoWithNested.class, Issue3728MapperWholeBeanFirst.class })
    void shouldNotReportWhenWholeNestedBeanMappedBeforeNestedProperty() {
    }

    @ProcessorTest
    @WithClasses({ Bean.class, NestedBean.class, BeanDtoWithNested.class, Issue3728MapperNestedPropertyFirst.class })
    void shouldNotReportWhenNestedPropertyMappedBeforeWholeNestedBean() {
    }

    @ProcessorTest
    @WithClasses({
        BeanWithDeep.class, NestedDeepBean.class, DeepBean.class, BeanDtoWithDeep.class,
        Issue3728MapperDeepWholeFirst.class
    })
    void shouldNotReportWhenWholeDeepBeanMappedBeforeDeepProperty() {
    }

    @ProcessorTest
    @WithClasses({
        BeanWithDeep.class, NestedDeepBean.class, DeepBean.class, BeanDtoWithDeep.class,
        Issue3728MapperDeepPropertyFirst.class
    })
    void shouldNotReportWhenDeepPropertyMappedBeforeWholeDeepBean() {
    }
}
