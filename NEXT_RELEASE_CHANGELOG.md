### Features

### Enhancements

* Avoid redundant null check for a source parameter already covered by the method's null guard (#3133)
* Support map keys that contain dots in `Mapping#source` by escaping the dot, e.g. `source = "a\\.b"` (#3066)
* Support mapping a single iterable or stream source parameter to a property of a bean (#3342)

### Bugs

* `NullValuePropertyMappingStrategy` not applied to collection and map properties in update methods with `NullValueCheckStrategy#ALWAYS` (#3390)

### Documentation

### Build

### Behaviour Change

#### `NullValuePropertyMappingStrategy` is applied to collections and maps with `NullValueCheckStrategy#ALWAYS` (#3390)

In update methods with `NullValueCheckStrategy#ALWAYS`, a `null` source collection or map used to leave the existing target collection or map untouched.
Now the `NullValuePropertyMappingStrategy` is applied, like for any other property: with the default `SET_TO_NULL` the target is set to `null`, with `SET_TO_DEFAULT` it is set to an empty collection or map, and with `CLEAR` it is cleared.
Use `NullValuePropertyMappingStrategy#IGNORE` to keep the existing target collection or map.

#### Iterable and stream source parameters are mapped by name even if one of their properties is mapped (#3342)

In methods with several source parameters, an iterable (from a java package) or stream source parameter was not mapped to the target property with the same name if one of its own properties, e.g. `Collection#isEmpty`, was implicitly mapped to another target property.
Now both are mapped. Use `@Mapping(target = "items", ignore = true)` to keep such a target property unmapped.
