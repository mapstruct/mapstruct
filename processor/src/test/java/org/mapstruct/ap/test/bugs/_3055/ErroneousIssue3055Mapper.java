/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3055;

import org.mapstruct.Mapper;
import org.mapstruct.SubclassMapping;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.FallbackTarget;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.Source;
import org.mapstruct.ap.test.bugs._3055.Issue3055Mapper.Target;

/**
 * @author Guman Pratap Singh
 */
@Mapper
public interface ErroneousIssue3055Mapper {

    @SubclassMapping(source = Source.class, target = FallbackTarget.class)
    Target map(Source source, String other);
}
