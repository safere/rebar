package org.rebar.re2j;

import org.rebar.common.BenchmarkConfig;
import org.rebar.common.InputMode;
import org.rebar.common.Workload;

final class Workloads {
  private Workloads() {}

  static Workload create(BenchmarkConfig config, InputMode mode) {
    return StringWorkloads.create(config);
  }
}
