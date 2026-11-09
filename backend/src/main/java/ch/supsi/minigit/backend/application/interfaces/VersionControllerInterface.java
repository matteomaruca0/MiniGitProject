package ch.supsi.minigit.backend.application.interfaces;

import java.time.Instant;
import java.util.List;

public interface VersionControllerInterface {

    String getApplicationName();

    String getVersion();

    Instant getBuildDate();

    List<String> getDevelopers();
}
