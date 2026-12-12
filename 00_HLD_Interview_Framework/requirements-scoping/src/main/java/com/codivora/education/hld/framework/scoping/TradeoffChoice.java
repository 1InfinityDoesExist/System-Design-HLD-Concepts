package com.codivora.education.hld.framework.scoping;

record TradeoffChoice(String axis, String optionA, String optionB, String chosen, String because) {

  TradeoffChoice {
    if (axis == null || axis.isBlank()) throw new IllegalArgumentException("axis required");
    if (chosen == null || chosen.isBlank()) throw new IllegalArgumentException("chosen required");
    if (because == null || because.isBlank())
      throw new IllegalArgumentException("because required");
  }
}
