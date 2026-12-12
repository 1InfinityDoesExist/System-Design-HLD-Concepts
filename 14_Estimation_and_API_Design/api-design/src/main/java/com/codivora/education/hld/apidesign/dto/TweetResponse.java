package com.codivora.education.hld.apidesign.dto;

import com.codivora.education.hld.apidesign.domain.Tweet;
import java.time.Instant;
import java.util.List;

public record TweetResponse(
    String id, String authorId, String text, List<String> mediaIds, Instant createdAt) {

  public static TweetResponse from(Tweet tweet) {
    return new TweetResponse(
        tweet.id(), tweet.authorId(), tweet.text(), tweet.mediaIds(), tweet.createdAt());
  }
}
