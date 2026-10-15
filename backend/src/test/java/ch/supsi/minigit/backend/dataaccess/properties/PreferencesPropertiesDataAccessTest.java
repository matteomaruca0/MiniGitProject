package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class PreferencesPropertiesDataAccessTest {

    @TempDir
    Path tempDir;

    private Path preferencesFile;
    private PreferencesPropertiesDataAccess dao;

    @BeforeEach
    void setUp() {
        preferencesFile = tempDir.resolve(".minigit").resolve("preferences.properties");
        dao = new PreferencesPropertiesDataAccess(preferencesFile);
    }

    @Test
    void testsRunWithATemporaryUserHome() {
        // set by surefire (pom.xml): the singletons used by the other tests must not touch the real user home
        assertTrue(Path.of(System.getProperty("user.home")).endsWith(Path.of("target", "test-home")));
    }

    @Test
    void defaultPreferencesFileIsInTheMinigitFolderOfTheUserHome() {
        String userHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        try {
            new PreferencesPropertiesDataAccess().getPreferences();
        } finally {
            System.setProperty("user.home", userHome);
        }

        assertTrue(Files.isRegularFile(tempDir.resolve(".minigit").resolve("preferences.properties")));
    }

    @Test
    void getPreferencesCreatesFolderAndFileWithDefaultsWhenMissing() throws IOException {
        Properties preferences = dao.getPreferences();

        assertEquals("en-US", preferences.getProperty("language"));
        assertEquals("filesystem", preferences.getProperty("persistence"));
        assertTrue(Files.isRegularFile(preferencesFile));

        String content = Files.readString(preferencesFile, StandardCharsets.UTF_8);
        assertTrue(content.contains("language=en-US"));
        assertTrue(content.contains("persistence=filesystem"));
    }

    @Test
    void getPreferencesLoadsExistingFile() throws IOException {
        Files.createDirectories(preferencesFile.getParent());
        Files.writeString(preferencesFile, "language=it-CH\npersistence=database\n", StandardCharsets.UTF_8);

        Properties preferences = dao.getPreferences();

        assertEquals("it-CH", preferences.getProperty("language"));
        assertEquals("database", preferences.getProperty("persistence"));
    }

    @Test
    void getPreferencesThrowsWhenFileHasMalformedEscape() throws IOException {
        Files.createDirectories(preferencesFile.getParent());
        Files.writeString(preferencesFile, "language=\\uZZZZ\n", StandardCharsets.UTF_8);

        PreferencesException exception = assertThrows(PreferencesException.class, () -> dao.getPreferences());

        assertNotNull(exception.getCause());
        assertEquals("preferences.error.fileRead", exception.getMessageKey());
        assertArrayEquals(new Object[]{preferencesFile.toString()}, exception.getMessageArguments());
    }

    @Test
    void getPreferencesThrowsWhenFileHasInvalidEncoding() throws IOException {
        Files.createDirectories(preferencesFile.getParent());
        Files.write(preferencesFile, new byte[]{(byte) 0xFF, (byte) 0xFE, (byte) 0xC3, (byte) 0x28});

        PreferencesException exception = assertThrows(PreferencesException.class, () -> dao.getPreferences());

        assertNotNull(exception.getCause());
    }

    @Test
    void getPreferencesThrowsWhenPathIsADirectory() throws IOException {
        Files.createDirectories(preferencesFile);

        PreferencesException exception = assertThrows(PreferencesException.class, () -> dao.getPreferences());

        assertNotNull(exception.getCause());
    }

    @Test
    void savePreferencesWritesFileThatCanBeReloaded() {
        Properties preferences = new Properties();
        preferences.setProperty("language", "it-CH");
        preferences.setProperty("persistence", "database");

        assertDoesNotThrow(() -> dao.savePreferences(preferences));

        Properties reloaded = new PreferencesPropertiesDataAccess(preferencesFile).getPreferences();
        assertEquals("it-CH", reloaded.getProperty("language"));
        assertEquals("database", reloaded.getProperty("persistence"));
    }

    @Test
    void savePreferencesOverwritesThePreviousPreferences() throws IOException {
        Files.createDirectories(preferencesFile.getParent());
        Files.writeString(preferencesFile, "language=en-US\npersistence=filesystem\n", StandardCharsets.UTF_8);
        Properties preferences = new Properties();
        preferences.setProperty("language", "it-CH");
        preferences.setProperty("persistence", "database");

        dao.savePreferences(preferences);

        assertEquals(preferences, dao.getPreferences());
    }

    @Test
    void savePreferencesRejectsNullPreferences() {
        assertThrows(NullPointerException.class, () -> dao.savePreferences(null));
        assertFalse(Files.exists(preferencesFile));
    }

    @Test
    void savePreferencesThrowsWhenFolderCannotBeCreated() throws IOException {
        // a regular file where the preferences folder should be
        Files.writeString(preferencesFile.getParent(), "not a folder");
        Properties defaults = dao.getDefaultPreferences();

        PreferencesException exception = assertThrows(PreferencesException.class, () -> dao.savePreferences(defaults));

        assertNotNull(exception.getCause());
        assertEquals("preferences.error.fileWrite", exception.getMessageKey());
        assertArrayEquals(new Object[]{preferencesFile.toString()}, exception.getMessageArguments());
    }

    @Test
    void getPreferencesThrowsWhenFileCannotBeCreated() throws IOException {
        Files.writeString(preferencesFile.getParent(), "not a folder");

        assertThrows(PreferencesException.class, () -> dao.getPreferences());
    }

    @Test
    void getDefaultPreferencesReturnsDefaults() {
        Properties defaults = dao.getDefaultPreferences();

        assertEquals("en-US", defaults.getProperty("language"));
        assertEquals("filesystem", defaults.getProperty("persistence"));
    }

    @Test
    void getSupportedValuesReturnsValuesFromResources() {
        assertEquals(List.of("en-US", "it-CH"), dao.getSupportedLanguages());
        assertEquals(List.of("filesystem", "database"), dao.getSupportedPersistences());
    }
}
