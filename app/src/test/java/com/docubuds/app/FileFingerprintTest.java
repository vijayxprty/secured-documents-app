package com.docubuds.app;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class FileFingerprintTest {
  @Test
  public void matchesStandardSha256() throws Exception {
    assertEquals(
        "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
        FileFingerprint.sha256("abc".getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  public void sameBytesMatchAndOneByteChangeDoesNot() throws Exception {
    byte[] a = {0, 1, 2, (byte) 255};
    assertEquals(FileFingerprint.sha256(a), FileFingerprint.sha256(a.clone()));
    byte[] b = a.clone();
    b[1] = 3;
    assertNotEquals(FileFingerprint.sha256(a), FileFingerprint.sha256(b));
  }

  @Test
  public void hashingPreservesOriginalBytes() throws Exception {
    byte[] a = {0, 1, (byte) 255};
    byte[] before = a.clone();
    FileFingerprint.sha256(a);
    assertArrayEquals(before, a);
  }
}
