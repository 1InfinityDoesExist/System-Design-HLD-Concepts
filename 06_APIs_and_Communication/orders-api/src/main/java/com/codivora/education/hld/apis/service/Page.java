package com.codivora.education.hld.apis.service;

import com.codivora.education.hld.apis.domain.Order;
import java.util.List;

public record Page(List<Order> items, Long nextCursor) {}
