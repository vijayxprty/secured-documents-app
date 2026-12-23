package com.docubuds.app;

import static org.junit.Assert.*;

import org.junit.Test;

public class AttachmentInfoTest {
  @Test
  public void missingMimeUsesRealExtensionIncludingHeic() {
    assertEquals(
        "image/heic", AttachmentInfo.mime("20261223_231009.HEIC", "application/octet-stream"));
    assertEquals("image/png", AttachmentInfo.mime("Screenshot 2026-12-24.png", null));
    assertEquals("application/pdf", AttachmentInfo.mime("Passport.pdf", ""));
  }

  @Test
  public void specificProviderMimeIsPreserved() {
    assertEquals("image/jpeg", AttachmentInfo.mime("document", "image/jpeg"));
    assertEquals(
        "application/vnd.ms-excel",
        AttachmentInfo.mime("document.xls", "application/vnd.ms-excel"));
  }

  @Test
  public void readableOriginalNamesAndUnicodeAreKept() {
    assertEquals(
        "घर के कागज़.heic",
        AttachmentInfo.importedName("घर के कागज़.heic", "image/heic", "fallback"));
    assertEquals(
        "20261223_231009.heic",
        AttachmentInfo.importedName("20261223_231009.heic", "image/heic", "fallback"));
  }

  @Test
  public void emptyNamesGetNonemptyTypedFallback() {
    assertEquals(
        "Imported file 123.png",
        AttachmentInfo.importedName("  ", "image/png", "Imported file 123"));
    assertEquals(
        "Imported file 456.pdf",
        AttachmentInfo.importedName(null, "application/pdf", "Imported file 456"));
    assertEquals("Imported file 789", AttachmentInfo.importedName(null, null, "Imported file 789"));
  }

  @Test
  public void unsafeNameCharactersAreSanitizedWithoutInventingContent() {
    assertEquals(
        "a_b_c_.jpg", AttachmentInfo.importedName("a/b\\c\u0001.jpg", "image/jpeg", "fallback"));
  }

  @Test
  public void fileTypesAreNotFakeDocumentPreviews() {
    assertEquals("HEIC image", AttachmentInfo.description("photo.heic", null));
    assertEquals("PDF document", AttachmentInfo.description("paper.pdf", null));
    assertEquals("DOCX file", AttachmentInfo.description("letter.docx", null));
    assertTrue(AttachmentInfo.previewable("paper.pdf", null));
    assertFalse(AttachmentInfo.previewable("letter.docx", null));
  }

  @Test
  public void imageLabelUsesActualMimeRatherThanMisleadingRenamedExtension() {
    assertEquals("PNG image", AttachmentInfo.description("holiday.txt", "image/png"));
    assertEquals("HEIC image", AttachmentInfo.description("photo.heic", "image/heif"));
  }

  @Test
  public void invalidRenameCannotCreateBrokenExportNames() {
    assertFalse(AttachmentInfo.validName("bad/name.png"));
    assertFalse(AttachmentInfo.validName("bad\\name.png"));
    assertFalse(AttachmentInfo.validName("bad\u0001name.png"));
    assertFalse(AttachmentInfo.validName(" "));
    assertTrue(AttachmentInfo.validName("घर के कागज़.png"));
  }

  @Test
  public void fileGeneratedSingleFileTitleTracksExplicitRename() {
    assertTrue(AttachmentInfo.followsFileRename("old.png", "Document", "old.png", 1));
  }

  @Test
  public void customTitlesAndMultiFileGroupsAreNeverOverwritten() {
    assertFalse(AttachmentInfo.followsFileRename("My passport", "Document", "old.png", 1));
    assertFalse(AttachmentInfo.followsFileRename("old.png", "Passport", "old.png", 1));
    assertFalse(AttachmentInfo.followsFileRename("old.png", "Document", "old.png", 2));
  }

  @Test
  public void filenameOnlyMatchesDoNotRepeatTheNameInSearchSnippets() {
    assertEquals(
        "", AttachmentInfo.meaningfulSnippet("photo.heic photo.heic", "photo.heic", "photo.heic"));
    assertEquals(
        "",
        AttachmentInfo.meaningfulSnippet("My passport photo.heic", "My passport", "photo.heic"));
  }

  @Test
  public void usefulOcrAndNoteExcerptsRemainVisible() {
    String snippet = "photo.heic renewal due September";
    assertEquals(snippet, AttachmentInfo.meaningfulSnippet(snippet, "photo.heic", "photo.heic"));
    assertEquals("", AttachmentInfo.meaningfulSnippet(null, "name", "file"));
  }
}
