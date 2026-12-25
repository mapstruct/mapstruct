### Features

* Support mapping a bean to a `Map<String, ???>` (#2504)

### Enhancements

### Bugs

### Documentation

### Build

### Internal

### Behaviour Change

#### The properties of a bean are added to a target `Map` (#2504)

A method with a bean as source and a map type of `java.util` or `java.util.concurrent` with `String` keys as target used to add no entry to the map, with the warning "No target property found for target". This was the case when the map was a `@MappingTarget`, was created by an `@ObjectFactory`, or had a type that can be instantiated, e.g. `HashMap`.
Now the properties of the bean are added to the map, and a property that cannot be mapped to the value type of the map is reported as an error.
Use `@BeanMapping(ignoreByDefault = true)` if e.g. only an `@AfterMapping` method should fill the map.
