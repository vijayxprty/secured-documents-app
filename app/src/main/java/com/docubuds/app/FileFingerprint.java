package com.docubuds.app;

import java.security.MessageDigest;

final class FileFingerprint {
  static String sha256(byte[] bytes) throws Exception {
    byte[] hash = MessageDigest.getInstance("SHA-256").digest(bytes);
    StringBuilder s = new StringBuilder(64);
    for (byte b : hash) s.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
    return s.toString();
  }
}
