package com.codivora.education.hld.apis.dto;

import com.codivora.education.hld.apis.domain.Order;

public record OrderV1Response(long id, String item, int quantity, String status) {

  public static OrderV1Response from(Order order) {
    return new OrderV1Response(order.id(), order.item(), order.quantity(), order.status());
  }
}
