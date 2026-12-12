package com.codivora.education.hld.distributed.consensus;

public final class FencedResource {
  private long highestTokenSeen;
  private String value = "initial";

  public boolean write(long token, String newValue) {
    if (token < highestTokenSeen) {
      return false;
    }
    highestTokenSeen = token;
    value = newValue;
    return true;
  }

  public long highestTokenSeen() {
    return highestTokenSeen;
  }

  public String value() {
    return value;
  }
}
