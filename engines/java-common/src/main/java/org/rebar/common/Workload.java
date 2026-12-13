package org.rebar.common;

/** One invocation of a prepared search. */
@FunctionalInterface
public interface Workload {
  int run() throws Exception;
}
