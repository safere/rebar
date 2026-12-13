package org.rebar.common;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

final class BenchmarkConfigTest {
  @Test
  void rejectsInvalidSettingsAndRepeatedPatterns() {
    String input = "model:5:count\npattern:1:a\nhaystack:1:a\n";
    for (String extra : new String[] {"pattern:1:b\n", "unicode:3:yes\n", "max-time:2:-1\n"}) {
      byte[] bytes = (input + extra).getBytes(StandardCharsets.UTF_8);
      assertThrows(
          IllegalArgumentException.class, () -> BenchmarkConfig.parse(bytes, InputMode.STRING));
    }
  }
}
