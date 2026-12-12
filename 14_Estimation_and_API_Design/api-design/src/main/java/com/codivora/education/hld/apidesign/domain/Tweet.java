package com.codivora.education.hld.apidesign.domain;

import java.time.Instant;
import java.util.List;

public record Tweet(
    long seq, String id, String authorId, String text, List<String> mediaIds, Instant createdAt) {

  public Tweet {
    mediaIds = mediaIds == null ? List.of() : List.copyOf(mediaIds);
  }
}
