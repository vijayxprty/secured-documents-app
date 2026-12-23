package com.docubuds.app;

import java.util.Locale;

/** Display metadata only; never renames or rewrites an existing attachment. */
final class AttachmentInfo {
  private AttachmentInfo() {}

  static String mime(String name, String supplied) {
    String type = supplied == null ? "" : supplied.trim().toLowerCase(Locale.ROOT);
    if (!type.isEmpty()
        && !type.equals("application/octet-stream")
        && !type.equals("binary/octet-stream")
        && !type.equals("application/unknown")) return type;
    String ext = extension(name);
    switch (ext) {
      case "jpg":
      case "jpeg":
        return "image/jpeg";
      case "png":
        return "image/png";
      case "heic":
        return "image/heic";
      case "heif":
        return "image/heif";
      case "webp":
        return "image/webp";
      case "gif":
        return "image/gif";
      case "avif":
        return "image/avif";
      case "bmp":
        return "image/bmp";
      case "pdf":
        return "application/pdf";
      case "txt":
        return "text/plain";
      default:
        return "application/octet-stream";
    }
  }

  static String extension(String name) {
    if (name == null) return "";
    int dot = name.lastIndexOf('.');
    if (dot < 0 || dot == name.length() - 1) return "";
    String ext = name.substring(dot + 1).toLowerCase(Locale.ROOT);
    return ext.matches("[a-z0-9]{1,12}") ? ext : "";
  }

  static String label(String name, String supplied) {
    String type = mime(name, supplied), ext = extension(name);
    if (type.equals("application/pdf")) return "PDF";
    if (type.startsWith("image/")) {
      if (type.equals("image/heif") && ext.equals("heic")) return "HEIC";
      String subtype = type.substring(6).replace("jpeg", "jpg");
      return subtype.length() <= 8 ? subtype.toUpperCase(Locale.ROOT) : "IMAGE";
    }
    if (type.startsWith("text/")) return ext.isEmpty() ? "TEXT" : ext.toUpperCase(Locale.ROOT);
    return ext.isEmpty() ? "FILE" : ext.toUpperCase(Locale.ROOT);
  }

  static String description(String name, String supplied) {
    String label = label(name, supplied), type = mime(name, supplied);
    return type.startsWith("image/")
        ? label + " image"
        : type.equals("application/pdf") ? "PDF document" : label + " file";
  }

  static boolean previewable(String name, String supplied) {
    String type = mime(name, supplied);
    return type.startsWith("image/") || type.equals("application/pdf");
  }

  static String importedName(String displayName, String mime, String fallbackBase) {
    String name =
        displayName == null ? "" : displayName.trim().replaceAll("[\\/\\\\\\p{Cntrl}]", "_");
    if (!name.isEmpty()) return name;
    String ext;
    switch (mime == null ? "" : mime.toLowerCase(Locale.ROOT)) {
      case "image/jpeg":
        ext = ".jpg";
        break;
      case "image/png":
        ext = ".png";
        break;
      case "image/heic":
        ext = ".heic";
        break;
      case "image/heif":
        ext = ".heif";
        break;
      case "image/webp":
        ext = ".webp";
        break;
      case "image/gif":
        ext = ".gif";
        break;
      case "image/avif":
        ext = ".avif";
        break;
      case "application/pdf":
        ext = ".pdf";
        break;
      case "text/plain":
        ext = ".txt";
        break;
      default:
        ext = "";
    }
    return fallbackBase + ext;
  }

  static boolean validName(String name) {
    if (name == null
        || name.trim().isEmpty()
        || name.length() > 180
        || name.contains("/")
        || name.contains("\\")) return false;
    for (int i = 0; i < name.length(); i++)
      if (Character.isISOControl(name.charAt(i))) return false;
    return true;
  }

  static boolean followsFileRename(String title, String type, String oldName, int fileCount) {
    return "Document".equals(type) && fileCount == 1 && oldName != null && oldName.equals(title);
  }

  static String meaningfulSnippet(String snippet, String title, String filename) {
    if (snippet == null) return "";
    String extra = snippet;
    if (title != null && !title.isEmpty()) extra = extra.replace(title, "");
    if (filename != null && !filename.isEmpty()) extra = extra.replace(filename, "");
    return extra.replace("…", "").trim().isEmpty() ? "" : snippet;
  }
}
