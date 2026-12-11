/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conditional.qualifier;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.Qualifier;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.ap.test.conditional.Employee;
import org.mapstruct.ap.test.conditional.EmployeeDto;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ErroneousConditionalMethodWithUnknownQualifierMapper {

    @Mapping(target = "ssid", source = "uniqueIdNumber", conditionQualifiedBy = UtilConditions.class)
    Employee mapAmerican(EmployeeDto employee);

    @Mapping(target = "nin", source = "uniqueIdNumber",
        conditionQualifiedBy = UtilConditions.class, conditionQualifiedByName = "british")
    Employee mapBritish(EmployeeDto employee);

    @Condition
    @Named("british")
    default boolean isBritishCitizen(EmployeeDto employeeDto) {
        return "UK".equals( employeeDto.getCountry() );
    }

    @Qualifier
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.CLASS)
    @interface UtilConditions {
    }
}
