package ch.supsi.minigit.backend.application.interfaces;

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
     * @throws IllegalStateException if the value is missing in the version resource
     */
    String getBuildDate();
}
