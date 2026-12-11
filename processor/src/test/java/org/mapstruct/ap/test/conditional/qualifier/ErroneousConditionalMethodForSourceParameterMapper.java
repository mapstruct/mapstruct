/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conditional.qualifier;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper
public interface ErroneousConditionalMethodForSourceParameterMapper {

    @Mapping(source = "orderDTO", target = "customerName",
        qualifiedByName = "customerName", conditionQualifiedByName = "hasCustomer")
    Order convertToOrder(OrderDTO orderDTO);

    @Condition
    @Named("hasCustomer")
    default boolean hasCustomer(OrderDTO orderDTO) {
        return orderDTO.getCustomerName() != null;
    }

    @Named("customerName")
    default String customerName(OrderDTO orderDTO) {
        return orderDTO.getCustomerName();
    }

    class OrderDTO {

        private String customerName;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }
    }

    class Order {

        private String customerName;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }
    }
}
