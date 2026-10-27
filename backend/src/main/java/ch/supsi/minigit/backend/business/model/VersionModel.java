package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.VersionBusinessInterface;
import ch.supsi.minigit.backend.business.interfaces.VersionDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.properties.VersionPropertiesDataAccess;

import java.util.Map;

public class VersionModel implements VersionBusinessInterface {

    private static final String APPLICATION_NAME_KEY = "application.name";
    private static final String VERSION_KEY = "application.version";
    private static final String BUILD_DATE_KEY = "application.build.date";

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
    public String getBuildDate() {
        return this.getRequired(BUILD_DATE_KEY);
    }

    private String getRequired(String key) {
        String value = this.versionInfo.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing version property '" + key + "'");
        }

        return value;
    }
}
