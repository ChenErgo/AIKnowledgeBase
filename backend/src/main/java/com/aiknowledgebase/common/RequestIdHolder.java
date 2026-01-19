package com.aiknowledgebase.common;

import java.util.UUID;

public final class RequestIdHolder {
  private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();

  private RequestIdHolder() {
  }

  public static void set(String requestId) {
    REQUEST_ID.set(requestId);
  }

  public static String get() {
    return REQUEST_ID.get();
  }

  public static String getOrCreate() {
    String current = REQUEST_ID.get();
    if (current == null || current.isBlank()) {
      current = UUID.randomUUID().toString();
      REQUEST_ID.set(current);
    }
    return current;
  }

  public static void clear() {
    REQUEST_ID.remove();
  }
}
