/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.tomap;

import java.time.LocalDate;
import java.util.List;

/**
 * @author Chinmay Jha
 */
public class Customer {

    private final String name;
    private final int age;
    private final LocalDate birthday;
    private final List<String> tags;
    private final Address address;

    public Customer(String name, int age, LocalDate birthday, List<String> tags, Address address) {
        this.name = name;
        this.age = age;
        this.birthday = birthday;
        this.tags = tags;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public List<String> getTags() {
        return tags;
    }

    public Address getAddress() {
        return address;
    }

    public static class Address {

        private final String street;
        private final String city;

        public Address(String street, String city) {
            this.street = street;
            this.city = city;
        }

        public String getStreet() {
            return street;
        }

        public String getCity() {
            return city;
        }
    }
}
