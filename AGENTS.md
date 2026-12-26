# MapStruct

MapStruct is a Java annotation processor that generates type-safe bean mappers at compile time.

## Pull Requests

These rules apply on top of [`CONTRIBUTING.md`](CONTRIBUTING.md).

### Before writing code

* Search the open and closed pull requests for the issue number, and read the comments of the issue:
  ```bash
  gh pr list --repo mapstruct/mapstruct --state all --search "1234"
  gh issue view 1234 --repo mapstruct/mapstruct --comments
  ```
* If there is an open pull request for the issue, stop and tell the user. Do not open a second one.
* If a pull request for the issue was closed without being merged, read why before trying again.
* Features need an issue or a [discussion](https://github.com/mapstruct/mapstruct/discussions) in which the maintainers agreed to the approach.
* Do not open pull requests for refactorings that nobody asked for.

### Changes

* One issue per pull request, without unrelated changes such as reformatting or cleanups.
* Do not edit `NEXT_RELEASE_CHANGELOG.md` or `copyright.txt`, even though older commits do. The maintainers update them in standalone commits.
* A bug fix needs a `@ProcessorTest` that fails without the fix.
* A new feature needs tests and an update of the reference documentation in `documentation/src/main/asciidoc`.
* Run the tests of the `processor` module before opening the pull request.

### Title and description

* Title: `#1234 Description of the change`. Do not use prefixes such as `fix:` or `feat:`. Leave out the number if there is no issue.
* Start the description with `Fixes #1234`. If only a part of the issue is solved, say which part and do not use `Fixes`.
* Describe the problem and the new behaviour. If the generated code changes, show it before and after.
* Mention behaviour changes for existing mappers.
* Do not list the changed classes or repeat the diff.
* Say which tests were run. Do not claim that tests pass if they were not run.

## Modules

* `core` / `core-jdk8` - Public API annotations (e.g. `@Mapper`, `@Mapping`, `@Condition`)
* `processor` - Annotation processor and its tests (most changes are here)
* `integrationtest` - Integration tests
* `documentation` - Reference guide
* `distribution` - Release packaging
* `build-config` - Checkstyle configuration and import control
* `parent` - Parent POM with the dependency versions

## Build Commands

The build requires Java 21 or later.

* `./mvnw install -DskipTests -DskipDistribution=true` - Build without tests, documentation and distribution
* `./mvnw verify -pl processor` - Build and test the processor module
* `./mvnw verify -pl processor -Dtest=<TestClass>` - Run a specific test class
* `./mvnw verify -pl processor -Dtest=<TestClass>#<methodName>` - Run a specific test method
* `./mvnw verify -pl integrationtest` - Run the integration tests

Commands with `-pl` use the other modules from the local Maven repository. Run the `install` command first, and again after changing one of those modules.

## Code Style

* Checkstyle runs as part of the build, see `build-config/src/main/resources/build-config/checkstyle.xml`
* Maximum line length of 120 characters, spaces only
* Java files need the license header from `etc/license.txt`
* No wildcard imports. Order: `java` / `javax`, third party, static, with an empty line between the groups
* The processor must not use the types of the `org.mapstruct` package directly, except in `org.mapstruct.ap.internal.gem` (enforced by `import-control.xml`). Use the gems instead
* Compare `TypeMirror`s with `Types#isSameType`, not `equals` (enforced by `etc/forbidden-apis.txt`)
* Formatter configurations: `etc/mapstruct.xml` (IntelliJ) and `etc/eclipse-formatter-config.xml` (Eclipse)

## Tests

* Use `@ProcessorTest` with a mapper instead of unit tests of the internals. It runs the test with both the JDK and the Eclipse compiler
* `@WithClasses({...})` on the class or method defines the classes to compile
* `@IssueKey("1234")` links a test to its GitHub issue
* `@ExpectedCompilationOutcome` checks expected compilation errors and warnings
* `@ProcessorOption` sets annotation processor options
* `GeneratedSource` (JUnit extension) checks the generated code. Use `addComparisonToFixtureFor(MapperClass.class)` to compare it with a fixture file
* Use AssertJ for assertions
* Tests for a specific bug go in `processor/src/test/java/org/mapstruct/ap/test/bugs/_1234/`
* Test classes are package-private

## Code Generation

The model classes in `processor/src/main/java/org/mapstruct/ap/internal/model/` are written with the FreeMarker templates in `processor/src/main/resources/org/mapstruct/ap/internal/model/`.

Packages in `org.mapstruct.ap.internal`:

* `processor` - Annotation processing pipeline
* `model` - Model of the generated code
* `model.source` - Model of the mapper source, read from the annotations
* `conversion` - Built-in type conversions
* `gem` - Generated accessors for the annotations (gem-tools)
* `writer` - Writes the model with FreeMarker
* `util` - Utilities
