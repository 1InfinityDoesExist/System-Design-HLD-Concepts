package com.codivora.education.hld.framework.scoping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class Palette {

  private Palette() {}

  static List<Symptom> recommend(List<Symptom> symptoms) {
    Map<BuildingBlock, Symptom> firstTrigger =
        symptoms.stream()
            .collect(
                Collectors.toMap(
                    Symptom::block, s -> s, (first, second) -> first, LinkedHashMap::new));
    return new ArrayList<>(firstTrigger.values());
  }
}
