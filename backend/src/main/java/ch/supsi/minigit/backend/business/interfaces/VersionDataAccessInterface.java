package ch.supsi.minigit.backend.business.interfaces;

import java.util.Map;

public interface VersionDataAccessInterface {

    /**
     * Returns the version information of the backend build, by key (e.g. application.version).
     *
     * @throws IllegalStateException if the version resource is missing or unreadable
     */
    Map<String, String> getVersionInfo();
}
