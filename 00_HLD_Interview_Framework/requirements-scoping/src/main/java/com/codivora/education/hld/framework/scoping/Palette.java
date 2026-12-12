package com.codivora.education.hld.framework.scoping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Palette {

  private Palette() {}

  static List<Symptom> recommend(List<Symptom> symptoms) {
    Map<BuildingBlock, Symptom> firstTrigger = new LinkedHashMap<>();
    for (Symptom s : symptoms) {
      firstTrigger.putIfAbsent(s.block(), s);
    }
    return new ArrayList<>(firstTrigger.values());
  }
}
