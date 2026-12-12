package com.codivora.education.hld.lb;

interface LoadBalancingStrategy {

  String name();

  String route(Request request);
}
