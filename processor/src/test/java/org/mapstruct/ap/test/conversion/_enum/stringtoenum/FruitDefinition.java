/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.conversion._enum.stringtoenum;

import java.util.List;

public class FruitDefinition {

    private FruitType fruitType;
    private List<FruitType> fruitTypes;

    public FruitType getFruitType() {
        return fruitType;
    }

    public void setFruitType(FruitType fruitType) {
        this.fruitType = fruitType;
    }

    public List<FruitType> getFruitTypes() {
        return fruitTypes;
    }

    public void setFruitTypes(List<FruitType> fruitTypes) {
        this.fruitTypes = fruitTypes;
    }
}
