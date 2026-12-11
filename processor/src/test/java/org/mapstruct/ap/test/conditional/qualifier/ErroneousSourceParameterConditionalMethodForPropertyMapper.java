/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conditional.qualifier;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.SourceParameterCondition;
import org.mapstruct.ap.test.conditional.Employee;
import org.mapstruct.ap.test.conditional.EmployeeDto;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ErroneousSourceParameterConditionalMethodForPropertyMapper {

    @Mapping(target = "ssid", source = "uniqueIdNumber", conditionQualifiedByName = "isAmericanCitizen")
    Employee map(EmployeeDto employee);

    @SourceParameterCondition
    @Named("isAmericanCitizen")
    default boolean isAmericanCitizen(EmployeeDto employeeDto) {
        return "US".equals( employeeDto.getCountry() );
    }
}
