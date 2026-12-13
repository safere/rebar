package ${runner.package};

import ${regex.package}.Pattern;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;
import org.rebar.common.JmhRunner;
import org.rebar.common.Workload;

/** JMH state that prepares and measures one workload in a fork. */
@State(Scope.Thread)
public class RegexBenchmark {
  /** Path to the Rebar KLV input supplied by the parent runner. */
  @Param("unset")
  public String inputPath;

  @Param("string")
  public String inputMode = "string";

  /** Result that the fork must reproduce before measuring. */
  @Param("0")
  public int expectedCount;

  private BenchmarkConfig config;
  private Workload workload;

  /** Runs in the parent JVM. JMH reconstructs the same workload in setup. */
  static void execute(InputMode mode, String... jvmArgs) throws Exception {
    byte[] raw = System.in.readAllBytes();
    BenchmarkConfig config = BenchmarkConfig.parse(raw, mode);
    if (config.model().equals("compile")) {
      JmhRunner.run(
          RegexBenchmark.class,
          jvmArgs,
          raw,
          config,
          mode,
          () -> Main.compilePattern(config, config.pattern()),
          Main.counter(config, mode));
    } else {
      Workload workload = Workloads.create(config, mode);
      JmhRunner.run(
          RegexBenchmark.class, jvmArgs, raw, config, mode, workload::run, Integer::intValue);
    }
  }

  /**
   * Prepares the workload and verifies its result before JMH measures it.
   *
   * @throws Exception if input parsing or workload execution fails
   */
  @Setup
  public void setup() throws Exception {
    InputMode mode = InputMode.parse(inputMode);
    config = BenchmarkConfig.parse(Files.readAllBytes(Path.of(inputPath)), mode);
    int actual;
    if (config.model().equals("compile")) {
      actual = Main.counter(config, mode).applyAsInt(compile());
    } else {
      workload = Workloads.create(config, mode);
      actual = workload.run();
    }
    if (actual != expectedCount) {
      throw new IllegalStateException(
          "JMH fork count " + actual + " differed from " + expectedCount);
    }
  }

  /**
   * Runs one measured invocation of the prepared workload.
   *
   * @return the workload result consumed by JMH
   * @throws Exception if the workload fails
   */
  @Benchmark
  public int run() throws Exception {
    return workload.run();
  }

  /**
   * Compiles a fresh pattern without searching the verification haystack.
   *
   * @return the compiled pattern consumed by JMH
   */
  @Benchmark
  public Pattern compile() {
    return Main.compilePattern(config, config.pattern());
  }
}
