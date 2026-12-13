package org.rebar.re2j;

import com.google.re2j.Pattern;
import java.io.InputStream;
import java.util.Properties;
import java.util.function.ToIntFunction;
import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;
import org.rebar.common.JmhRunner;
import org.rebar.common.Workload;

/** Entry point for Rebar's RE2/J engine. */
public final class Main {
  private Main() {}

  /**
   * Runs a Rebar workload or prints the RE2/J version.
   *
   * @param args optionally {@code version}
   * @throws Exception if input parsing or workload execution fails
   */
  public static void main(String... args) throws Exception {
    if (args.length == 1 && args[0].equals("version")) {
      printVersion();
      return;
    }
    if (args.length != 0) {
      throw new IllegalArgumentException("usage: Main [version]");
    }

    InputMode mode = InputMode.STRING;
    byte[] raw = System.in.readAllBytes();
    BenchmarkConfig config = BenchmarkConfig.parse(raw, mode);
    String[] jvmArgs = {};
    if (config.model().equals("compile")) {
      JmhRunner.run(
          Re2jBenchmark.class,
          jvmArgs,
          raw,
          config,
          mode,
          () -> compilePattern(config, config.pattern()),
          counter(config, mode));
    } else {
      Workload workload = Workloads.create(config, mode);
      JmhRunner.run(
          Re2jBenchmark.class, jvmArgs, raw, config, mode, workload::run, Integer::intValue);
    }
  }

  static ToIntFunction<Pattern> counter(BenchmarkConfig config, InputMode mode) {
    return pattern -> StringWorkloads.countMatches(pattern, config.haystack());
  }

  static Pattern compilePattern(BenchmarkConfig config, String regex) {
    int flags = 0;
    if (config.caseInsensitive()) {
      flags |= Pattern.CASE_INSENSITIVE;
    }
    // RE2/J always uses Unicode case folding and ASCII Perl character classes.
    // There is no flag corresponding to Rebar's Unicode toggle.
    return Pattern.compile(regex, flags);
  }

  private static void printVersion() throws Exception {
    Properties properties = new Properties();
    try (InputStream stream = Main.class.getResourceAsStream("/re2j-version.properties")) {
      if (stream == null) {
        throw new IllegalStateException("RE2/J version metadata is missing");
      }
      properties.load(stream);
    }
    String version = properties.getProperty("version");
    if (version == null) {
      throw new IllegalStateException("RE2/J version metadata has no version");
    }
    System.out.printf(
        "RE2/J %s (%s %s)%n",
        version, System.getProperty("java.vm.name"), System.getProperty("java.vm.version"));
  }
}
