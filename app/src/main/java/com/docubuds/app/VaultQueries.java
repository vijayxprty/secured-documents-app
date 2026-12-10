package com.docubuds.app;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

final class VaultQueries {
  static int expiryBucket(String value, LocalDate today) {
    try {
      long days = ChronoUnit.DAYS.between(today, LocalDate.parse(value));
      return days < 0 ? 0 : days <= 30 ? 1 : 2;
    } catch (Exception e) {
      return 3;
    }
  }

  static String normal(String value) {
    return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
  }

  static boolean contains(String value, String query) {
    return normal(value).contains(normal(query));
  }

  static boolean tagged(String tags, String query) {
    if (normal(query).isEmpty()) return true;
    for (String tag : tags.split(",")) if (normal(tag).equals(normal(query))) return true;
    return false;
  }

  static String snippet(String value, String query) {
    String clean = value.replaceAll("\\s+", " ").trim();
    int at = normal(clean).indexOf(normal(query));
    int start = at < 0 ? 0 : Math.max(0, at - 35);
    int end = Math.min(clean.length(), start + 130);
    return (start > 0 ? "…" : "") + clean.substring(start, end) + (end < clean.length() ? "…" : "");
  }
}
