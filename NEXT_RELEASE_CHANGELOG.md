### Features

### Enhancements

* Avoid redundant null check for a source parameter already covered by the method's null guard (#3133)
* Support map keys that contain dots in `Mapping#source` by escaping the dot, e.g. `source = "a\\.b"` (#3066)

### Bugs

* `NullValuePropertyMappingStrategy` not applied to collection and map properties in update methods with `NullValueCheckStrategy#ALWAYS` (#3390)
* Apply defaults when one of several source parameters is `null`, including in updates (#2436)
* Apply defaults when an update maps its only source directly and that source is `null` (#3819)

### Documentation

### Build

### Behaviour Change

#### `NullValuePropertyMappingStrategy` is applied to collections and maps with `NullValueCheckStrategy#ALWAYS` (#3390)

In update methods with `NullValueCheckStrategy#ALWAYS`, a `null` source collection or map used to leave the existing target collection or map untouched.
Now the `NullValuePropertyMappingStrategy` is applied, like for any other property: with the default `SET_TO_NULL` the target is set to `null`, with `SET_TO_DEFAULT` it is set to an empty collection or map, and with `CLEAR` it is cleared.
Use `NullValuePropertyMappingStrategy#IGNORE` to keep the existing target collection or map.

#### Defaults for null source parameters (#2436, #3819)

When one source is `null` and another is present, MapStruct now applies `defaultValue` or evaluates `defaultExpression` for top-level target properties.
This also applies with `NullValueMappingStrategy.RETURN_DEFAULT` and to updates that map their only source directly.
MapStruct still skips mappings when a custom `@SourceParameterCondition` returns `false`.
As with `expression`, `java( s1.getOther() )` in a `defaultExpression` throws a `NullPointerException` if `s1` is `null`.
