package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.interfaces.PreferencesDataAccessInterface;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

public class PreferencesPropertiesDataAccess implements PreferencesDataAccessInterface {

    private static final String DEFAULT_PREFERENCES_RESOURCE = "/preferences/default-user-preferences.properties";
    private static final String SUPPORTED_LANGUAGES_RESOURCE = "/preferences/supported-languages.properties";
    private static final String SUPPORTED_PERSISTENCES_RESOURCE = "/preferences/supported-persistence.properties";

    private static final String PREFERENCES_DIRECTORY = ".minigit";
    private static final String PREFERENCES_FILE = "preferences.properties";

    private static PreferencesPropertiesDataAccess myself;

    private final Path preferencesFilePath;

    protected PreferencesPropertiesDataAccess() {
        this(Path.of(System.getProperty("user.home"), PREFERENCES_DIRECTORY, PREFERENCES_FILE));
    }

    // allows tests to use a temporary file instead of the real one in the user home
    PreferencesPropertiesDataAccess(Path preferencesFilePath) {
        this.preferencesFilePath = preferencesFilePath;
    }

    public static PreferencesPropertiesDataAccess getInstance() {
        if (myself == null) {
            myself = new PreferencesPropertiesDataAccess();
        }

        return myself;
    }

    @Override
    public Map<String, String> getPreferences() {
        if (Files.notExists(this.preferencesFilePath)) {
            // first start: create the file with the default preferences
            Map<String, String> defaultPreferences = this.getDefaultPreferences();
            this.savePreferences(defaultPreferences);
            return defaultPreferences;
        }

        try (Reader reader = Files.newBufferedReader(this.preferencesFilePath, StandardCharsets.UTF_8)) {
            Properties preferences = new Properties();
            preferences.load(reader);
            return toMap(preferences);
        } catch (IOException | IllegalArgumentException e) {
            // IllegalArgumentException: malformed unicode escape sequence in the file
            throw new PreferencesException("preferences.error.fileRead", e, this.preferencesFilePath.toString());
        }
    }

    @Override
    public Map<String, String> getDefaultPreferences() {
        return toMap(this.loadResource(DEFAULT_PREFERENCES_RESOURCE));
    }

    @Override
    public List<String> getSupportedLanguages() {
        return this.loadSupportedValues(SUPPORTED_LANGUAGES_RESOURCE);
    }

    @Override
    public List<String> getSupportedPersistences() {
        return this.loadSupportedValues(SUPPORTED_PERSISTENCES_RESOURCE);
    }

    @Override
    public void savePreferences(Map<String, String> preferences) {
        Objects.requireNonNull(preferences, "preferences must not be null");

        Properties properties = new Properties();
        properties.putAll(preferences);

        try {
            Files.createDirectories(this.preferencesFilePath.getParent());
            try (Writer writer = Files.newBufferedWriter(this.preferencesFilePath, StandardCharsets.UTF_8)) {
                properties.store(writer, this.buildFileComment());
            }
        } catch (IOException e) {
            throw new PreferencesException("preferences.error.fileWrite", e, this.preferencesFilePath.toString());
        }
    }

    // Properties is only the format of the files: the business layer gets the preferences as a map
    private static Map<String, String> toMap(Properties properties) {
        return properties.stringPropertyNames().stream()
                .collect(Collectors.toUnmodifiableMap(key -> key, properties::getProperty));
    }

    private String buildFileComment() {
        return "MiniGit user preferences" + System.lineSeparator()
                + "language: " + String.join(", ", this.getSupportedLanguages()) + System.lineSeparator()
                + "persistence: " + String.join(", ", this.getSupportedPersistences());
    }

    private Properties loadResource(String resourcePath) {
        try (InputStream inputStream = this.getClass().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new PreferencesException("preferences.error.resourceMissing", resourcePath);
            }

            Properties properties = new Properties();
            properties.load(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            return properties;
        } catch (IOException | IllegalArgumentException e) {
            throw new PreferencesException("preferences.error.resourceRead", e, resourcePath);
        }
    }

    // the values are returned in the order of their keys (e.g. l1, l2, ...)
    private List<String> loadSupportedValues(String resourcePath) {
        Properties properties = this.loadResource(resourcePath);

        return properties.stringPropertyNames().stream()
                .sorted()
                .map(key -> properties.getProperty(key).trim())
                .toList();
    }
}
