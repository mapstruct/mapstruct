### Features

### Enhancements

* Avoid redundant null check for a source parameter already covered by the method's null guard (#3133)
* Support map keys that contain dots in `Mapping#source` by escaping the dot, e.g. `source = "a\\.b"` (#3066)
* Support mapping a single iterable or stream source parameter to a property of a bean (#3342)
* Report an error for a `locale` that is not a well-formed IETF BCP 47 language tag, e.g. `de_CH` instead of `de-CH`, and trim surrounding whitespace with a warning (#3628)
* Speed up the resolution of generic mapping methods for types with deep hierarchies (#3435)

### Bugs

* `NullValuePropertyMappingStrategy` not applied to collection and map properties in update methods with `NullValueCheckStrategy#ALWAYS` (#3390)
* `@Condition` applied to the wrong source parameter in mapping methods with multiple source parameters (#4037)
* `@Condition` for a shared supertype applied to the source parameter instead of the property (#3209)
* `NullValuePropertyMappingStrategy` not applied in update methods to collection and map properties that only have a setter, e.g. in a builder (#3552)
* Generated code does not compile for `EnumSet` and `EnumMap` properties in update methods with `NullValuePropertyMappingStrategy#SET_TO_DEFAULT` (#3552)
* Generated code does not compile when a mapping method returns a supertype of the wrapper of a primitive target, e.g. `Number` for `int` (#3432)
* Generic bounds ignored for wildcard source types with an explicit `@Mapping` (#2947)
* Internal error (`ClassCastException`) when a mapped bean declares an `equals` overload with a primitive or array parameter, such as `equals(int)` (#4182)
* Wrong locale used for `numberFormat` with `locale` when converting between primitive or wrapper number types and `String` (#3628)
* Processor options and enum transformation configurations not recognised under a Turkish default locale, e.g. `mapstruct.defaultInjectionStrategy=field` (#4189)

### Documentation

* Use consistent Java code blocks in the Javadoc (#3588)
* Document escaping dots in map keys for `Mapping#source` (#3066)
* Document that a `@Condition` method that only takes a source parameter is not applied to properties (#4037)
* Document mapping an iterable source parameter to a target property (#3342)

### Build

* Add preflight checks to the release workflow (version, existing tag, GPG key expiry and Sonatype credentials) before anything is pushed (#4169)
* Cache the Maven distribution, dependencies and JDK in CI (#4186)

### Internal

* Simplify array suffix trimming in `Type#trimSimpleClassName` (#4125)
* Resolve the subclass mapping source parameter before selecting the mapping method (#4121)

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

#### `NullValuePropertyMappingStrategy` is applied to collections and maps without a getter (#3552)

In update methods, a `null` source collection or map used to leave a target property without a getter (e.g. in a builder), or any target property with `CollectionMappingStrategy#TARGET_IMMUTABLE`, untouched.
Now the setter is called, like for any other property: with `null` for the default `SET_TO_NULL`, and with an empty collection or map for `SET_TO_DEFAULT` (if the type can be instantiated without arguments, which is e.g. not the case for `EnumMap`).
The same happens when a source presence checker returns `false`.
Use `NullValuePropertyMappingStrategy#IGNORE` to keep the existing value.

#### Iterable and stream source parameters are mapped by name even if one of their properties is mapped (#3342)

In methods with several source parameters, an iterable (from a java package) or stream source parameter was not mapped to the target property with the same name if one of its own properties, e.g. `Collection#isEmpty`, was implicitly mapped to another target property.
Now both are mapped. Use `@Mapping(target = "items", ignore = true)` to keep such a target property unmapped.

#### A `locale` that is not a well-formed language tag is reported as an error (#3628)

The `locale` of `@Mapping`, `@IterableMapping` and `@MapMapping` is passed to `Locale#forLanguageTag`, which silently uses the root locale for a language tag that is not well-formed, e.g. `de_CH`.
Now such a `locale` is reported as an error, and surrounding whitespace, e.g. in `"de "`, is removed with a warning.
Use the IETF BCP 47 form of the language tag, e.g. `de-CH`.

### Previous Release Notes

* [1.7.0.RC1](https://github.com/mapstruct/mapstruct/releases/tag/1.7.0.RC1)
* [1.7.0.Beta2](https://github.com/mapstruct/mapstruct/releases/tag/1.7.0.Beta2)
* [1.7.0.Beta1](https://github.com/mapstruct/mapstruct/releases/tag/1.7.0.Beta1)
