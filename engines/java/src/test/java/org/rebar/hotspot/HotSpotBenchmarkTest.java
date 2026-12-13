package org.rebar.hotspot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;

final class HotSpotBenchmarkTest {
  @Test
  void compilesFreshPatternsWithJavaUnicodeFlags(@TempDir Path directory) throws Exception {
    Path input = directory.resolve("compile.klv");
    Files.writeString(
        input,
        "model:7:compile\npattern:2:é\nhaystack:5:É é\ncase-insensitive:4:true\nunicode:4:true\n");
    RegexBenchmark benchmark = new RegexBenchmark();
    benchmark.inputPath = input.toString();
    benchmark.expectedCount = 2;
    benchmark.setup();
    Pattern first = benchmark.compile();
    assertNotSame(first, benchmark.compile());
    assertEquals(
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS,
        first.flags());
  }

  @Test
  void countsEmptyCapturesAndSkipsUnmatchedGroups() throws Exception {
    assertEquals(3, run("count-captures", "(a)()(b)?", "a"));
    assertEquals(6, run("grep-captures", "(a)()(b)?", "a\r\na\n"));
  }

  @Test
  void grepPreservesEmbeddedCarriageReturns() throws Exception {
    assertEquals(1, run("grep", "^a$", "a\r\na\ra\n"));
  }

  @Test
  void spansUseUtf16CodeUnits() throws Exception {
    assertEquals(2, run("count-spans", ".", "😀"));
  }

  private static int run(String model, String pattern, String haystack) throws Exception {
    BenchmarkConfig config =
        new BenchmarkConfig(
            model,
            pattern,
            false,
            false,
            haystack,
            haystack.getBytes(java.nio.charset.StandardCharsets.UTF_8),
            1,
            0,
            0,
            0);
    return Workloads.create(config, InputMode.STRING).run();
  }
}
