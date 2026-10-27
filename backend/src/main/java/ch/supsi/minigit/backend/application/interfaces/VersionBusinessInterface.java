package ch.supsi.minigit.backend.application.interfaces;

import java.time.Instant;
import java.util.List;

public interface VersionBusinessInterface {

    /**
     * @throws IllegalStateException if the value is missing in the version resource
     */
    String getApplicationName();

    /**
     * @throws IllegalStateException if the value is missing in the version resource
     */
    String getVersion();

    /**
     * The moment of the build: the clients show it in the time zone and with the date format of the user.
     *
     * @throws IllegalStateException if the value is missing in the version resource or it is not an ISO-8601 date
     */
    Instant getBuildDate();

    /**
     * The developers of the application, in the order of the version resource.
     *
     * @throws IllegalStateException if the value is missing in the version resource
     */
    List<String> getDevelopers();
}
