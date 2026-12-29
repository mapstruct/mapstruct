/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.bugs._3157;

public class BookDto {

    private Long id;
    private String name;
    private String title;
    private Double price;

    public BookDto(Long id, String name, String title, Double price) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public Double getPrice() {
        return price;
    }
}
