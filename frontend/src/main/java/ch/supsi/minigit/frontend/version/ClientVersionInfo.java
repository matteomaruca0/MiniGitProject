package ch.supsi.minigit.frontend.version;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Properties;

public class ClientVersionInfo implements ClientVersionInfoInterface {

    private static final String RESOURCE = "frontend/version.properties";

    private final Properties properties;

    protected ClientVersionInfo() {
        this.properties = loadProperties();
    }

    @Override
    public String getVersion() {
        return getRequired("application.version");
    }

    @Override
    public Instant getBuildDate() {
        String buildDate = getRequired("application.build.date");

        try {
            return OffsetDateTime.parse(buildDate).toInstant();
        } catch (DateTimeParseException e) {
            throw new IllegalStateException("Invalid build date '" + buildDate + "' in " + RESOURCE, e);
        }
    }

    private Properties loadProperties() {
        Properties loadedProperties = new Properties();
        try (InputStream input = ClientVersionInfo.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Missing resource: " + RESOURCE);
            }
            loadedProperties.load(input);
            return loadedProperties;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read resource: " + RESOURCE, e);
        }
    }

    private String getRequired(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing property '" + key + "' in " + RESOURCE);
        }
        return value;
    }
}
