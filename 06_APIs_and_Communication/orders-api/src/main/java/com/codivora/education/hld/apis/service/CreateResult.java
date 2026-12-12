package com.codivora.education.hld.apis.service;

import com.codivora.education.hld.apis.domain.Order;

public record CreateResult(Order order, boolean created) {}
