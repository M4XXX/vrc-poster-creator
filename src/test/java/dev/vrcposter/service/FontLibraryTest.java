package dev.vrcposter.service;

import dev.vrcposter.TestFonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FontLibraryTest {

    @TempDir
    Path tempDir;

    private FontLibrary library() {
        return new FontLibrary(tempDir.resolve("fonts"));
    }

    @Test
    void list_beforeAnyImport_isEmpty() {
        assertEquals(List.of(), library().list());
    }

    @Test
    void importFont_copiesFileAndListsIt() throws IOException {
        Path source = Files.copy(TestFonts.serif(), tempDir.resolve("My Font.ttf"));

        var imported = library().importFont(source);
        Files.delete(source);

        assertEquals("My Font.ttf", imported.fileName());
        assertNotNull(imported.font());
        assertEquals(List.of("My Font.ttf"), library().list());
        assertTrue(library().load("My Font.ttf").isPresent());
    }

    @Test
    void importFont_fileThatIsNotAFont_throwsAndKeepsLibraryEmpty() throws IOException {
        Path source = Files.writeString(tempDir.resolve("broken.ttf"), "not a font");

        assertThrows(IOException.class, () -> library().importFont(source));
        assertEquals(List.of(), library().list());
    }

    @Test
    void importFont_otherExtension_throws() throws IOException {
        Path source = Files.copy(TestFonts.serif(), tempDir.resolve("font.zip"));

        assertThrows(IOException.class, () -> library().importFont(source));
        assertEquals(List.of(), library().list());
    }

    @Test
    void importFont_fileAlreadyInLibrary_succeeds() throws IOException {
        var first = library().importFont(TestFonts.serif());

        var again = library().importFont(tempDir.resolve("fonts").resolve(first.fileName()));

        assertEquals(first.fileName(), again.fileName());
    }

    @Test
    void load_missingFile_isEmpty() {
        assertTrue(library().load("gone.ttf").isEmpty());
    }
}
