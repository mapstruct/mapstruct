### Features

### Enhancements

* Avoid redundant null check for a source parameter already covered by the method's null guard (#3133)
* Support map keys that contain dots in `Mapping#source` by escaping the dot, e.g. `source = "a\\.b"` (#3066)

### Bugs

* `NullValuePropertyMappingStrategy` not applied to collection and map properties in update methods with `NullValueCheckStrategy#ALWAYS` (#3390)
* Internal error (`ClassCastException`) when a mapped bean declares an `equals` overload with a primitive or array parameter, such as `equals(int)` (#4182)

### Documentation

### Build

### Behaviour Change

#### `NullValuePropertyMappingStrategy` is applied to collections and maps with `NullValueCheckStrategy#ALWAYS` (#3390)

In update methods with `NullValueCheckStrategy#ALWAYS`, a `null` source collection or map used to leave the existing target collection or map untouched.
Now the `NullValuePropertyMappingStrategy` is applied, like for any other property: with the default `SET_TO_NULL` the target is set to `null`, with `SET_TO_DEFAULT` it is set to an empty collection or map, and with `CLEAR` it is cleared.
Use `NullValuePropertyMappingStrategy#IGNORE` to keep the existing target collection or map.
