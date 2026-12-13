package org.rebar.hotspot;

import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;

/** Entry point for java/hotspot. */
public final class Main {
  private Main() {}

  public static void main(String... args) throws Exception {
    if (args.length == 1 && args[0].equals("version")) {
      System.out.printf(
          "%s %s%n", System.getProperty("java.vm.name"), System.getProperty("java.vm.version"));
      return;
    }
    if (args.length != 0) {
      throw new IllegalArgumentException("usage: Main [version]");
    }
    RegexBenchmark.execute(InputMode.STRING);
  }

  static ToIntFunction<Pattern> counter(BenchmarkConfig config, InputMode mode) {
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
}
