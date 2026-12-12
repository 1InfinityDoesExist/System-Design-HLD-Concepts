package com.codivora.education.hld.apis.controller;

import com.codivora.education.hld.apis.dto.CreateOrderRequest;
import com.codivora.education.hld.apis.dto.OrderV1Response;
import com.codivora.education.hld.apis.dto.PageResponse;
import com.codivora.education.hld.apis.service.CreateResult;
import com.codivora.education.hld.apis.service.OrderService;
import com.codivora.education.hld.apis.service.Page;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/orders")
public class OrderV1Controller {

  private static final int MAX_LIMIT = 100;

  private final OrderService service;

  public OrderV1Controller(OrderService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<OrderV1Response> create(
      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
      @Valid @RequestBody CreateOrderRequest request) {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new IllegalArgumentException("Idempotency-Key header is required for POST");
    }
    CreateResult result = service.createIdempotent(idempotencyKey, request);
    OrderV1Response body = OrderV1Response.from(result.order());
    HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
    return ResponseEntity.status(status)
        .header("Idempotent-Replay", String.valueOf(!result.created()))
        .body(body);
  }

  @GetMapping
  public PageResponse<OrderV1Response> list(
      @RequestParam(required = false) Long cursor, @RequestParam(defaultValue = "20") int limit) {
    if (limit < 1 || limit > MAX_LIMIT) {
      throw new IllegalArgumentException("limit must be between 1 and " + MAX_LIMIT);
    }
    Page page = service.page(cursor, limit);
    List<OrderV1Response> items = page.items().stream().map(OrderV1Response::from).toList();
    String nextCursor = page.nextCursor() == null ? null : String.valueOf(page.nextCursor());
    return new PageResponse<>(items, nextCursor);
  }
}
