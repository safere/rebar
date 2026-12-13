package org.rebar.safere;

import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;
import org.rebar.common.Workload;

/** Creates a Rebar workload for the selected SafeRE input mode. */
final class Workloads {
  private Workloads() {}

  static Workload create(BenchmarkConfig config, InputMode mode) {
    return mode == InputMode.STRING ? StringWorkloads.create(config) : Utf8Workloads.create(config);
  }
}
