package com.codivora.education.hld.apidesign.service;

import com.codivora.education.hld.apidesign.domain.Tweet;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class TweetService {
  private final ConcurrentSkipListMap<Long, Tweet> bySeq = new ConcurrentSkipListMap<>();
  private final Map<String, Tweet> byId = new ConcurrentHashMap<>();
  private final Map<String, String> idempotencyKeys = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong();

  public Tweet create(String authorId, String text, List<String> mediaIds, String idempotencyKey) {
    if (hasKey(idempotencyKey)) {
      String existingId = idempotencyKeys.get(idempotencyKey);
      if (existingId != null) {
        return byId.get(existingId);
      }
    }
    long seq = sequence.incrementAndGet();
    Tweet tweet = new Tweet(seq, "tw_" + seq, authorId, text, mediaIds, Instant.now());
    bySeq.put(seq, tweet);
    byId.put(tweet.id(), tweet);
    if (hasKey(idempotencyKey)) {
      String winner = idempotencyKeys.putIfAbsent(idempotencyKey, tweet.id());
      if (winner != null) {
        return byId.get(winner);
      }
    }
    return tweet;
  }

  public Optional<Tweet> get(String id) {
    return Optional.ofNullable(byId.get(id));
  }

  public FeedResult feed(int limit, Long cursor) {
    ConcurrentNavigableMap<Long, Tweet> view =
        cursor == null ? bySeq : bySeq.headMap(cursor, false);
    List<Tweet> page = view.descendingMap().values().stream().limit(limit).toList();
    Long nextCursor =
        page.size() == limit && !page.isEmpty() ? page.get(page.size() - 1).seq() : null;
    return new FeedResult(page, nextCursor);
  }

  private static boolean hasKey(String key) {
    return key != null && !key.isBlank();
  }
}
