# Shared Java benchmark harness

Each runner inherits the Maven configuration here. Build from the engine
directory with `mvn clean verify`. Maven compiles the shared sources and tests
alongside that engine's sources. Each build has its own JMH metadata, runtime
dependencies, and output directory. No local Maven install step is needed.

Edit the [templates](src/main/templates/) to change the String workloads or
JMH benchmark state. Maven substitutes the runner and regex package names
before annotation processing. The generated code in
`target/generated-sources/rebar` calls each engine's concrete `Pattern` and
`Matcher` APIs directly. SafeRE handles byte inputs in its own UTF-8 workloads.

## Timing and verification

The parent parses Rebar's KLV input and computes a result count. With a
positive measurement budget, it starts one JMH fork with one thread. Setup
reconstructs the workload and checks the count against the parent. Rebar
checks the reported count against the benchmark definition.

JMH runs one warmup iteration when both warmup limits are positive, then one
measurement iteration. Each uses the full time budget for that phase. JMH
`SampleTime` samples individual operations. The runner emits
`duration_ns,count` pairs. If necessary, it selects samples across the
duration distribution to respect `max-iters`. That limit applies to reported
samples. The number of operations inside an iteration depends on JMH.

Search setup decodes or validates input and compiles the pattern. Grep
workloads split lines during each invocation. The regex-redux model includes
compilation and replacement in the operation. The compile model returns a
fresh pattern to JMH. Its verification search runs outside the timed method.
These measurements describe a warmed JVM and a single fork.

A zero measurement budget uses the direct path. To check the forked path
during development, send KLV input with a positive time budget to the runner.
Run JMH checks serially because JMH takes a process lock.
