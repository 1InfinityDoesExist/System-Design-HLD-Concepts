package com.codivora.education.hld.apidesign.web;

import com.codivora.education.hld.apidesign.domain.Tweet;
import com.codivora.education.hld.apidesign.dto.CreateTweetRequest;
import com.codivora.education.hld.apidesign.dto.FeedPage;
import com.codivora.education.hld.apidesign.dto.TweetResponse;
import com.codivora.education.hld.apidesign.service.FeedResult;
import com.codivora.education.hld.apidesign.service.NotFoundException;
import com.codivora.education.hld.apidesign.service.TweetService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tweets")
public class TweetController {
  private final TweetService service;

  public TweetController(TweetService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<TweetResponse> create(
      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
      @RequestHeader(value = "X-User-Id", defaultValue = "u_demo") String userId,
      @Valid @RequestBody CreateTweetRequest request) {
    Tweet tweet = service.create(userId, request.text(), request.mediaIds(), idempotencyKey);
    return ResponseEntity.created(URI.create("/api/v1/tweets/" + tweet.id()))
        .body(TweetResponse.from(tweet));
  }

  @GetMapping("/{id}")
  public TweetResponse get(@PathVariable String id) {
    return service
        .get(id)
        .map(TweetResponse::from)
        .orElseThrow(() -> new NotFoundException("no tweet with id " + id));
  }

  @GetMapping
  public FeedPage feed(
      @RequestParam(defaultValue = "10") int limit, @RequestParam(required = false) String cursor) {
    FeedResult result = service.feed(Math.clamp(limit, 1, 100), parseCursor(cursor));
    List<TweetResponse> items = result.tweets().stream().map(TweetResponse::from).toList();
    String next = result.nextCursor() == null ? null : String.valueOf(result.nextCursor());
    return new FeedPage(items, next);
  }

  private static Long parseCursor(String cursor) {
    return cursor == null || cursor.isBlank() ? null : Long.valueOf(cursor);
  }
}
