package com.docubuds.app;

import java.time.*;

final class CheckInTiming {
  static long next(long now, int days, ZoneId zone) {
    ZonedDateTime current = Instant.ofEpochMilli(now).atZone(zone);
    ZonedDateTime next = current.toLocalDate().plusDays(days).atTime(11, 0).atZone(zone);
    if (next.toInstant().toEpochMilli() <= now) next = next.plusDays(1);
    return next.toInstant().toEpochMilli();
  }
}
