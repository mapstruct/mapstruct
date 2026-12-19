### Features

### Enhancements

* Avoid redundant null check for a source parameter already covered by the method's null guard (#3133)
* Support map keys that contain dots in `Mapping#source` by escaping the dot, e.g. `source = "a\\.b"` (#3066)

### Bugs

* `NullValuePropertyMappingStrategy` not applied to collection and map properties in update methods with `NullValueCheckStrategy#ALWAYS` (#3390)
* `@Condition` applied to the wrong source parameter in mapping methods with multiple source parameters (#4037)
* `@Condition` for a shared supertype applied to the source parameter instead of the property (#3209)

### Documentation

### Build

### Behaviour Change

#### `NullValuePropertyMappingStrategy` is applied to collections and maps with `NullValueCheckStrategy#ALWAYS` (#3390)

In update methods with `NullValueCheckStrategy#ALWAYS`, a `null` source collection or map used to leave the existing target collection or map untouched.
Now the `NullValuePropertyMappingStrategy` is applied, like for any other property: with the default `SET_TO_NULL` the target is set to `null`, with `SET_TO_DEFAULT` it is set to an empty collection or map, and with `CLEAR` it is cleared.
Use `NullValuePropertyMappingStrategy#IGNORE` to keep the existing target collection or map.

#### `@Condition` methods that only take a source parameter are no longer applied to properties (#4037, #3209)

A `@Condition` method that only takes a source parameter, e.g. `@Condition boolean shouldMap(Source source)`, used to be applied to every property, with the source parameter as argument.
This also applied unrelated conditions: in `Target map(Source source, String slotId)`, `@Condition boolean isNotBlank(String value)` was applied to `Integer` properties as `isNotBlank( slotId )`.
To keep the check for a property, also take the value of the source property: `@Condition boolean shouldMap(Source source, String value)`.
To check the source parameter before mapping it, use `@SourceParameterCondition`.
