/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._4165;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface Issue4165Mapper {

    @Mapping(target = "customerName", conditionQualifiedByName = "doesNotExist")
    OrderDto mapWithUnknownCondition(Order order);

    class Order {
        private String customerName;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }
    }

    class OrderDto {
        private String customerName;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }
    }
}
