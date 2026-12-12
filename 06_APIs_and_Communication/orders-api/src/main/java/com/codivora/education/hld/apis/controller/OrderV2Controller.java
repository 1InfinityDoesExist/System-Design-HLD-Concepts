package com.codivora.education.hld.apis.controller;

import com.codivora.education.hld.apis.dto.OrderV2Response;
import com.codivora.education.hld.apis.dto.PageResponse;
import com.codivora.education.hld.apis.service.OrderService;
import com.codivora.education.hld.apis.service.Page;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/orders")
public class OrderV2Controller {

  private static final int MAX_LIMIT = 100;

  private final OrderService service;

  public OrderV2Controller(OrderService service) {
    this.service = service;
  }

  @GetMapping
  public PageResponse<OrderV2Response> list(
      @RequestParam(required = false) Long cursor, @RequestParam(defaultValue = "20") int limit) {
    if (limit < 1 || limit > MAX_LIMIT) {
      throw new IllegalArgumentException("limit must be between 1 and " + MAX_LIMIT);
    }
    Page page = service.page(cursor, limit);
    List<OrderV2Response> items = page.items().stream().map(OrderV2Response::from).toList();
    String nextCursor = page.nextCursor() == null ? null : String.valueOf(page.nextCursor());
    return new PageResponse<>(items, nextCursor);
  }
}
