package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.interfaces.VersionDataAccessInterface;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

public class VersionPropertiesDataAccess implements VersionDataAccessInterface {

    // filled by Maven at build time with the project version and the build timestamp
    private static final String VERSION_RESOURCE = "/backend/version.properties";

    private static VersionPropertiesDataAccess myself;

    protected VersionPropertiesDataAccess() {}

    public static VersionPropertiesDataAccess getInstance() {
        if (myself == null) {
            myself = new VersionPropertiesDataAccess();
        }

        return myself;
    }

    @Override
    public Map<String, String> getVersionInfo() {
        try (InputStream inputStream = this.getClass().getResourceAsStream(VERSION_RESOURCE)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing resource: " + VERSION_RESOURCE);
            }

            Properties properties = new Properties();
            properties.load(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

            // Properties is only the format of the file: the business layer gets the version information as a map
            return properties.stringPropertyNames().stream()
                    .collect(Collectors.toUnmodifiableMap(key -> key, properties::getProperty));
        } catch (IOException | IllegalArgumentException e) {
            // IllegalArgumentException: malformed unicode escape sequence in the file
            throw new IllegalStateException("Unable to read resource: " + VERSION_RESOURCE, e);
        }
    }
}
