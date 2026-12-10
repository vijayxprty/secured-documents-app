package com.docubuds.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
public class CheckInTimingTest {
 @Test public void fortnightUsesCalendarDaysAtEleven() {
  ZoneId z=ZoneId.of("Asia/Kolkata"); long now=ZonedDateTime.of(2026,12,10,17,30,0,0,z).toInstant().toEpochMilli();
  assertEquals(ZonedDateTime.of(2026,12,24,11,0,0,0,z).toInstant().toEpochMilli(),CheckInTiming.next(now,14,z));
 }
 @Test public void keepsLocalHourAcrossDaylightSaving() {
  ZoneId z=ZoneId.of("America/New_York"); long now=ZonedDateTime.of(2026,3,1,15,0,0,0,z).toInstant().toEpochMilli();
  assertEquals(ZonedDateTime.of(2026,3,8,11,0,0,0,z).toInstant().toEpochMilli(),CheckInTiming.next(now,7,z));
 }
 @Test public void overdueRearmNeverSchedulesInPast() {
  ZoneId z=ZoneId.of("UTC");long now=Instant.parse("2026-12-10T22:00:00Z").toEpochMilli();
  assertEquals(Instant.parse("2026-12-11T11:00:00Z").toEpochMilli(),CheckInTiming.next(now,0,z));
 }
}
