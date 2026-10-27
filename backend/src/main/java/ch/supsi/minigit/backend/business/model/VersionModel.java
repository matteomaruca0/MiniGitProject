package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.VersionBusinessInterface;
import ch.supsi.minigit.backend.business.interfaces.VersionDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.properties.VersionPropertiesDataAccess;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class VersionModel implements VersionBusinessInterface {

    private static final String APPLICATION_NAME_KEY = "application.name";
    private static final String VERSION_KEY = "application.version";
    private static final String BUILD_DATE_KEY = "application.build.date";
    private static final String DEVELOPERS_KEY = "application.developers";

    private static final String DEVELOPERS_SEPARATOR = ",";

    private static VersionModel myself;

    private final Map<String, String> versionInfo;

    protected VersionModel(VersionDataAccessInterface versionDao) {
        this.versionInfo = versionDao.getVersionInfo();
    }

    public static VersionModel getInstance() {
        if (myself == null) {
            myself = new VersionModel(VersionPropertiesDataAccess.getInstance());
        }

        return myself;
    }

    @Override
    public String getApplicationName() {
        return this.getRequired(APPLICATION_NAME_KEY);
    }

    @Override
    public String getVersion() {
        return this.getRequired(VERSION_KEY);
    }

    @Override
    public Instant getBuildDate() {
        String buildDate = this.getRequired(BUILD_DATE_KEY);

        try {
            // the format of maven.build.timestamp.format in the pom, e.g. 2026-09-24T11:43:00Z
            return OffsetDateTime.parse(buildDate).toInstant();
        } catch (DateTimeParseException e) {
            throw new IllegalStateException("Invalid build date '" + buildDate + "'", e);
        }
    }

    @Override
    public List<String> getDevelopers() {
        return Arrays.stream(this.getRequired(DEVELOPERS_KEY).split(DEVELOPERS_SEPARATOR))
                .map(String::trim)
                .filter(developer -> !developer.isEmpty())
                .toList();
    }

    private String getRequired(String key) {
        String value = this.versionInfo.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing version property '" + key + "'");
        }

        return value;
    }
}
