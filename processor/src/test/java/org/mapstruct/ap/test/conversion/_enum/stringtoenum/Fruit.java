/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import java.util.List;

public class Fruit {

    private String fruitType;
    private List<String> fruitTypes;

    public String getFruitType() {
        return fruitType;
    }

    public void setFruitType(String fruitType) {
        this.fruitType = fruitType;
    }

    public List<String> getFruitTypes() {
        return fruitTypes;
    }

    public void setFruitTypes(List<String> fruitTypes) {
        this.fruitTypes = fruitTypes;
    }
}
