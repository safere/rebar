package org.rebar.common;

public enum InputMode {
  STRING("string"),
  UTF8("utf8");

  private final String argument;

  InputMode(String argument) {
    this.argument = argument;
  }

  public String argument() {
    return argument;
  }

  public static InputMode parse(String argument) {
    return switch (argument) {
      case "string" -> STRING;
      case "utf8" -> UTF8;
      default -> throw new IllegalArgumentException("unknown input mode: " + argument);
    };
  }
}
