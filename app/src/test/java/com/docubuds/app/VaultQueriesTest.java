package com.docubuds.app;

import static org.junit.Assert.*;

import java.time.LocalDate;
import org.junit.Test;

public class VaultQueriesTest {
  @Test
  public void dateBoundaries() {
    LocalDate d = LocalDate.of(2026, 12, 11);
    assertEquals(0, VaultQueries.expiryBucket("2026-12-10", d));
    assertEquals(1, VaultQueries.expiryBucket("2026-12-11", d));
    assertEquals(1, VaultQueries.expiryBucket("2027-01-10", d));
    assertEquals(2, VaultQueries.expiryBucket("2027-01-11", d));
  }

  @Test
  public void missingAndInvalidDates() {
    assertEquals(3, VaultQueries.expiryBucket("", LocalDate.now()));
    assertEquals(3, VaultQueries.expiryBucket("bad-date", LocalDate.now()));
  }

  @Test
  public void exactTagsIgnoreCaseAndSpaces() {
    assertTrue(VaultQueries.tagged(" Tax, Home ", "home"));
    assertFalse(VaultQueries.tagged("homework,tax", "home"));
    assertTrue(VaultQueries.tagged("", ""));
  }

  @Test
  public void snippetsShowMatchingText() {
    String text = "a".repeat(160) + " unique match " + "z".repeat(160);
    String snippet = VaultQueries.snippet(text, "unique");
    assertTrue(snippet.contains("unique"));
    assertTrue(snippet.startsWith("…"));
    assertTrue(snippet.length() <= 132);
    assertEquals("", VaultQueries.snippet("", ""));
  }

  @Test
  public void matchingIsCaseInsensitive() {
    assertTrue(VaultQueries.contains("Offer Letter", "letter"));
    assertFalse(VaultQueries.contains("Offer Letter", "passport"));
  }
}
