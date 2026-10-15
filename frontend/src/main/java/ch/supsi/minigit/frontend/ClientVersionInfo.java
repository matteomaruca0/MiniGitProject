package ch.supsi.minigit.frontend;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ClientVersionInfo {

    private static final String RESOURCE = "frontend/version.properties";

    private final Properties properties;

    public ClientVersionInfo() {
        this.properties = loadProperties();
    }

    public String getApplicationName() {
        return getRequired("application.name");
    }

    public String getVersion() {
        return getRequired("application.version");
    }

    public String getBuildDate() {
        return getRequired("application.build.date");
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
