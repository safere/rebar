# Java HotSpot

The `java/hotspot` runner uses the JDK's [java.util.regex] engine.
Build it with JDK 21 or newer and Maven 3.9 or newer. Set `JAVA_HOME` and
put its `bin` directory first on `PATH` so Maven and Rebar use the same JDK.

From the repository root, run:

```sh
./target/release/rebar build -e '^java/hotspot$'
```

To build and test this runner directly, run `mvn clean verify` in this
directory. The version command reports the VM name and version. Rebar
checks the VM name against the HotSpot and OpenJDK Server VM names.

## Measurements

The [shared Java harness](../java-common/README.md) generates the same
String workloads for HotSpot, RE2/J, and SafeRE. HotSpot calls the JDK's
`Pattern` and `Matcher` methods directly. The runner uses JMH SampleTime
with one fork, one thread, and Rebar's warmup and measurement budgets.
The previous runner used a manual timing loop. Record the runner revision
when comparing results across this change.

The compile model measures warmed `Pattern.compile` calls. Each invocation
returns a fresh pattern for JMH to consume. The parent and fork check its
match count outside the timed operation. The JVM can optimize repeated
compilation of the same pattern, so these results describe steady-state
compilation. The curated suite includes all 12 single-pattern compilation
workloads. The Dictionary and Nosey Parker multi-pattern workloads require
a runner that accepts more than one pattern.

## Input and matching

The runner strictly decodes UTF-8 and reports spans in UTF-16 code units.
It accepts one pattern per workload, except for regex-redux, which supplies
its own patterns. Rebar's case-insensitive option sets `CASE_INSENSITIVE`.
Unicode mode enables both `UNICODE_CASE` and `UNICODE_CHARACTER_CLASS`.

Grep splits at LF and strips a trailing CR from each line. An embedded
bare CR stays in the line. The capture models check `Matcher.start(group)`
for participation, including group zero and empty captures. This avoids
allocating a String for each participating group.

[java.util.regex]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/util/regex/Pattern.html
