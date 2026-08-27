# Kover multi-module merge: silent capability collision

Minimal reproduction for [a bug](https://github.com/Kotlin/kotlinx-kover/issues/825) in Kover's built-in multi-module merge
(`dependencies { kover(project(...)) }`): when two projects in the merge have the same
`project.name` (but different Gradle paths / directories), the merge silently keeps only one of
them — no error, no warning.

## Structure

Two Kotlin/JVM modules, both literally named `core`, but nested under different parents:

```
:a:core   (com.example.a.Foo, tested by FooTest)
:b:core   (com.example.b.Bar, tested by BarTest)
```

The root project is the Kover "merging module" and declares both as `kover(project(...))`
dependencies — exactly the setup from the
[Kover docs](https://kotlin.github.io/kotlinx-kover/gradle-plugin/#merging-reports-from-different-modules).

The root `build.gradle.kts` also forces every project onto the same `group` (`allprojects { group
= "com.example" }`). **This is required to trigger the bug** — left unset, Gradle's default
per-project group already differs by parent path (e.g. `kover-merge-capability-bug.a` for `:a:core`
vs `kover-merge-capability-bug.b` for `:b:core`), which keeps the two "core" modules naturally
distinct and masks the collision entirely. Any real multi-module repo that publishes everything
under one shared Maven group (the normal case) hits this.

## Reproduce

```bash
./gradlew :koverXmlReport
cat build/reports/kover/merged.xml
```

**Expected:** the merged XML contains packages for both `com/example/a` and `com/example/b`.

**Actual:** only one of the two appears (in this repro, `:a:core` is the one that survives — which
one "wins" isn't the point, the point is that one is silently dropped). The build succeeds with no
error or warning either way.

## Confirming the root cause

```bash
./gradlew :a:core:outgoingVariants
./gradlew :b:core:outgoingVariants
```

Both show the identical default capability for their Kover variants:

```
Variant koverArtifactJvm
Capabilities
    - com.example:core:unspecified (default capability)
```

Since both `:a:core` and `:b:core` have `project.name == "core"` (Gradle's default capability is
`group:project.name`), they're indistinguishable to whatever Kover uses internally to key the
merge — one is silently dropped instead of the merge either succeeding correctly or failing loudly
(as Gradle's own capability-conflict documentation says a real capability conflict should).
