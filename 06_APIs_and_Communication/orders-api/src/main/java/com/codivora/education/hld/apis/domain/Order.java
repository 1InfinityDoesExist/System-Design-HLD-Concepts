package com.codivora.education.hld.apis.domain;

import java.math.BigDecimal;

public record Order(long id, String item, int quantity, BigDecimal unitPrice, String status) {

  public BigDecimal amount() {
    return unitPrice.multiply(BigDecimal.valueOf(quantity));
  }
}
