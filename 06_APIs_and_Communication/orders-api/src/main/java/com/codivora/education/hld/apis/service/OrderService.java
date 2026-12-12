package com.codivora.education.hld.apis.service;

import com.codivora.education.hld.apis.domain.Order;
import com.codivora.education.hld.apis.dto.CreateOrderRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

  private final NavigableMap<Long, Order> orders = new ConcurrentSkipListMap<>();
  private final Map<String, Long> idempotencyKeys = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong();

  public CreateResult createIdempotent(String idempotencyKey, CreateOrderRequest request) {
    boolean[] created = {false};
    long id =
        idempotencyKeys.computeIfAbsent(
            idempotencyKey,
            key -> {
              created[0] = true;
              return store(request).id();
            });
    return new CreateResult(orders.get(id), created[0]);
  }

  private Order store(CreateOrderRequest request) {
    long id = sequence.incrementAndGet();
    Order order = new Order(id, request.item(), request.quantity(), request.unitPrice(), "CREATED");
    orders.put(id, order);
    return order;
  }

  public Page page(Long cursor, int limit) {
    NavigableMap<Long, Order> view = cursor == null ? orders : orders.tailMap(cursor, false);
    List<Order> items = new ArrayList<>();
    Long last = null;
    for (Order order : view.values()) {
      if (items.size() >= limit) break;
      items.add(order);
      last = order.id();
    }
    Long nextCursor = last != null && orders.higherKey(last) != null ? last : null;
    return new Page(items, nextCursor);
  }
}
