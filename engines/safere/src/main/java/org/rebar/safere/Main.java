package org.rebar.safere;

import java.io.InputStream;
import java.util.Properties;
import java.util.function.ToIntFunction;
import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;
import org.rebar.common.JmhRunner;
import org.rebar.common.Workload;
import org.safere.Pattern;
import org.safere.Utf8Input;

/** Entry point for Rebar's SafeRE engines. */
public final class Main {
  private Main() {}

  /**
   * Runs a Rebar workload or prints the SafeRE version.
   *
   * @param args {@code string} or {@code utf8}, optionally followed by {@code version}
   * @throws Exception if input parsing or workload execution fails
   */
  public static void main(String... args) throws Exception {
    if (args.length < 1 || args.length > 2) {
      throw new IllegalArgumentException("usage: Main <string|utf8> [version]");
    }
    InputMode mode = InputMode.parse(args[0]);
    if (args.length == 2 && args[1].equals("version")) {
      printVersion();
      return;
    }
    if (args.length != 1) {
      throw new IllegalArgumentException("usage: Main <string|utf8> [version]");
    }

    byte[] raw = System.in.readAllBytes();
    BenchmarkConfig config = BenchmarkConfig.parse(raw, mode);
    String[] jvmArgs = {};
    if ("vector".equals(System.getProperty("org.safere.experimental.vectorScanProvider"))) {
      jvmArgs =
          new String[] {
            "--add-modules=jdk.incubator.vector",
            "-Dorg.safere.experimental.vectorScanProvider=vector"
          };
    }
    if (config.model().equals("compile")) {
      JmhRunner.run(
          SafeReBenchmark.class,
          jvmArgs,
          raw,
          config,
          mode,
          () -> compilePattern(config, config.pattern()),
          counter(config, mode));
    } else {
      Workload workload = Workloads.create(config, mode);
      JmhRunner.run(
          SafeReBenchmark.class, jvmArgs, raw, config, mode, workload::run, Integer::intValue);
    }
  }

  static ToIntFunction<Pattern> counter(BenchmarkConfig config, InputMode mode) {
    if (mode == InputMode.UTF8) {
      Utf8Input input = Utf8Input.validated(config.haystackBytes());
      return pattern -> Utf8Workloads.countMatches(pattern, input);
    }
    return pattern -> StringWorkloads.countMatches(pattern, config.haystack());
  }

  static Pattern compilePattern(BenchmarkConfig config, String regex) {
    int flags = 0;
    if (config.caseInsensitive()) {
      flags |= Pattern.CASE_INSENSITIVE;
    }
    if (config.unicode()) {
      flags |= Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;
    }
    return Pattern.compile(regex, flags);
  }

  private static void printVersion() throws Exception {
    Properties properties = new Properties();
    try (InputStream stream =
        Pattern.class.getResourceAsStream("/META-INF/maven/org.safere/safere/pom.properties")) {
      if (stream == null) {
        throw new IllegalStateException("SafeRE version metadata is missing");
      }
      properties.load(stream);
    }
    String version = properties.getProperty("version");
    if (version == null) {
      throw new IllegalStateException("SafeRE version metadata has no version");
    }
    System.out.printf(
        "SafeRE %s (%s %s; scanner=%s)%n",
        version,
        System.getProperty("java.vm.name"),
        System.getProperty("java.vm.version"),
        System.getProperty("org.safere.experimental.vectorScanProvider", "swar"));
  }
}
