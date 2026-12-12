package com.codivora.education.hld.apis.dto;

import com.codivora.education.hld.apis.domain.Order;
import java.math.BigDecimal;

public record OrderV2Response(
    long id, String sku, int quantity, BigDecimal amount, String currency, String status) {

  public static OrderV2Response from(Order order) {
    return new OrderV2Response(
        order.id(), order.item(), order.quantity(), order.amount(), "USD", order.status());
  }
}
