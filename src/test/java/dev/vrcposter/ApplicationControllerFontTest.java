package dev.vrcposter;

import dev.vrcposter.repository.DatabaseManager;
import dev.vrcposter.repository.RepositoryException;
import dev.vrcposter.repository.SessionData;
import dev.vrcposter.repository.SessionRepository;
import dev.vrcposter.repository.migration.Migration001_InitialSchema;
import dev.vrcposter.repository.migration.MigrationRunner;
import dev.vrcposter.service.FontLibrary;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationControllerFontTest {

    @TempDir
    Path tempDir;

    private DatabaseManager db;
    private ApplicationController controller;

    @BeforeEach
    void setUp() throws RepositoryException {
        db = new DatabaseManager(tempDir.resolve("test.db"));
        db.initialize();
        new MigrationRunner(db, List.of(new Migration001_InitialSchema())).run();
    }

    @AfterEach
    void tearDown() throws RepositoryException {
        controller.shutdown();
        db.close();
    }

    /** A controller as it would be after an app start with the given saved session. */
    private ApplicationController start(SessionData saved) {
        SessionRepository sessions = new SessionRepository() {
            @Override public void save(SessionData data) {}
            @Override public Optional<SessionData> load() { return Optional.ofNullable(saved); }
        };
        controller = new ApplicationController(db, sessions, new FontLibrary(tempDir.resolve("fonts")));
        return controller;
    }

    @Test
    void newSession_usesDefaultFont() {
        start(null);
        assertNull(controller.getPosterModel().getFont());
        assertNull(controller.toSessionData().fontFile);
    }

    @Test
    void importFont_selectsItAndSavesItWithTheSession() throws IOException {
        start(null);

        String name = controller.importFont(TestFonts.serif());

        assertEquals(name, controller.getPosterModel().getFont().fileName());
        assertEquals(name, controller.toSessionData().fontFile);
        assertEquals(List.of(name), controller.listFonts());
    }

    @Test
    void restart_keepsSelectedFont() throws Exception {
        start(null);
        String name = controller.importFont(TestFonts.serif());
        SessionData saved = controller.toSessionData();
        controller.shutdown();
        db.initialize();

        start(saved);

        assertEquals(name, controller.getPosterModel().getFont().fileName());
    }

    @Test
    void restart_savedFontNoLongerThere_usesDefaultFont() {
        SessionData saved = new SessionData();
        saved.fontFile = "gone.ttf";

        start(saved);

        assertNull(controller.getPosterModel().getFont());
    }

    @Test
    void selectFont_null_returnsToDefaultFont() throws IOException {
        start(null);
        controller.importFont(TestFonts.serif());

        controller.selectFont(null);

        assertNull(controller.getPosterModel().getFont());
        assertNull(controller.toSessionData().fontFile);
    }
}
