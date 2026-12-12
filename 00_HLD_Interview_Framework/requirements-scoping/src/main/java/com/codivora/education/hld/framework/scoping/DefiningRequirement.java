package com.codivora.education.hld.framework.scoping;

record DefiningRequirement(String property, String deepDiveTarget) {

  DefiningRequirement {
    if (property == null || property.isBlank())
      throw new IllegalArgumentException("property required");
    if (deepDiveTarget == null || deepDiveTarget.isBlank())
      throw new IllegalArgumentException("deepDiveTarget required");
  }
}
