package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.model.PreferencesModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Loads the preferences with the real model and the real properties DAO on a temporary folder.
 */
class PreferencesLoadingIntegrationTest {

    @TempDir
    Path tempDir;

    private Path preferencesFolder;
    private Path preferencesFile;

    @BeforeEach
    void setUp() {
        this.preferencesFolder = this.tempDir.resolve(".minigit");
        this.preferencesFile = this.preferencesFolder.resolve("preferences.properties");
    }

    @AfterEach
    void restorePermissions() throws IOException {
        // Lets @TempDir delete everything even after a test removed the permissions.
        if (isPosix()) {
            if (Files.exists(this.preferencesFolder)) {
                Files.setPosixFilePermissions(this.preferencesFolder, PosixFilePermissions.fromString("rwx------"));
            }
            if (Files.exists(this.preferencesFile)) {
                Files.setPosixFilePermissions(this.preferencesFile, PosixFilePermissions.fromString("rw-------"));
            }
        }
    }

    @Test
    void validFileIsLoadedWithoutErrors() throws IOException {
        writePreferences("language=it-CH\npersistence=database\n");

        PreferencesModel model = loadModel();

        assertEquals("it-CH", model.getLanguage());
        assertEquals("database", model.getPersistence());
        assertTrue(model.getErrorsLoadingPreferences().isEmpty());
    }

    @Test
    void missingFileIsReportedAndCreatedWithDefaults() throws IOException {
        PreferencesModel model = loadModel();

        assertEquals(List.of("preferences.error.fileMissing"), messageKeys(model));
        assertArrayEquals(new Object[]{this.preferencesFile.toString()},
                model.getErrorsLoadingPreferences().get(0).getMessageArguments());
        assertDefaults(model);
        assertFileContainsDefaults();
    }

    @Test
    void unsupportedValueIsReportedAndRepaired() throws IOException {
        writePreferences("language=fr\npersistence=database\n");

        PreferencesModel model = loadModel();

        assertEquals(List.of("preferences.error.unsupportedLanguage"), messageKeys(model));
        assertEquals("fr", model.getErrorsLoadingPreferences().get(0).getMessageArguments()[0]);
        assertEquals("en-US", model.getLanguage());
        assertEquals("database", model.getPersistence());
        String content = Files.readString(this.preferencesFile, StandardCharsets.UTF_8);
        assertTrue(content.contains("language=en-US"));
        assertTrue(content.contains("persistence=database"));
    }

    @Test
    void malformedFileIsReportedAndRewrittenWithDefaults() throws IOException {
        writePreferences("language=\\u00ZZ\npersistence=database\n");

        PreferencesModel model = loadModel();

        assertEquals(List.of("preferences.error.fileRead"), messageKeys(model));
        assertArrayEquals(new Object[]{this.preferencesFile.toString()},
                model.getErrorsLoadingPreferences().get(0).getMessageArguments());
        assertDefaults(model);
        assertFileContainsDefaults();
    }

    @Test
    void missingFileInANotWritableFolderIsReportedWithASingleWriteError() throws IOException {
        assumePermissionsAreEnforced();
        Files.createDirectories(this.preferencesFolder);
        Files.setPosixFilePermissions(this.preferencesFolder, PosixFilePermissions.fromString("r-x------"));

        PreferencesModel model = loadModel();

        assertEquals(List.of("preferences.error.fileMissing", "preferences.error.fileWrite"), messageKeys(model));
        for (MiniGitException error : model.getErrorsLoadingPreferences()) {
            assertArrayEquals(new Object[]{this.preferencesFile.toString()}, error.getMessageArguments());
        }
        assertDefaults(model);
    }

    @Test
    void fileThatIsNeitherReadableNorWritableIsReported() throws IOException {
        assumePermissionsAreEnforced();
        writePreferences("language=it-CH\npersistence=database\n");
        Files.setPosixFilePermissions(this.preferencesFile, PosixFilePermissions.fromString("---------"));

        PreferencesModel model = loadModel();

        assertEquals(List.of("preferences.error.fileRead", "preferences.error.fileWrite"), messageKeys(model));
        assertDefaults(model);
    }

    @Test
    void loadingErrorsCannotBeModifiedFromOutside() {
        PreferencesModel model = loadModel();

        assertThrows(UnsupportedOperationException.class, () -> model.getErrorsLoadingPreferences().clear());
        assertEquals(1, model.getErrorsLoadingPreferences().size());
    }

    private PreferencesModel loadModel() {
        // The constructor is protected: an anonymous subclass makes it reachable from this package.
        return new PreferencesModel(new PreferencesPropertiesDataAccess(this.preferencesFile)) {
        };
    }

    private void writePreferences(String content) throws IOException {
        Files.createDirectories(this.preferencesFolder);
        Files.writeString(this.preferencesFile, content, StandardCharsets.UTF_8);
    }

    private void assertFileContainsDefaults() throws IOException {
        String content = Files.readString(this.preferencesFile, StandardCharsets.UTF_8);
        assertTrue(content.contains("language=en-US"));
        assertTrue(content.contains("persistence=filesystem"));
    }

    private static void assertDefaults(PreferencesModel model) {
        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    private static List<String> messageKeys(PreferencesModel model) {
        return model.getErrorsLoadingPreferences().stream().map(MiniGitException::getMessageKey).toList();
    }

    private static boolean isPosix() {
        return FileSystems.getDefault().supportedFileAttributeViews().contains("posix");
    }

    private static void assumePermissionsAreEnforced() {
        assumeTrue(isPosix(), "POSIX permissions are not supported");
        assumeTrue(!"root".equals(System.getProperty("user.name")), "root ignores file permissions");
    }
}
