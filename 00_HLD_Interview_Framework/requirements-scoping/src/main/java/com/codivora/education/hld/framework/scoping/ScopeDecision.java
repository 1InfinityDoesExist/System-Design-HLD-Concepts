package com.codivora.education.hld.framework.scoping;

record ScopeDecision(String feature, boolean inScope, String rationale) {

  ScopeDecision {
    if (feature == null || feature.isBlank())
      throw new IllegalArgumentException("feature required");
    if (rationale == null || rationale.isBlank())
      throw new IllegalArgumentException("rationale required");
  }
}
