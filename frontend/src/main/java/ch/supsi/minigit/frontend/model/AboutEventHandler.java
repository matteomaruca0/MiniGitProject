package ch.supsi.minigit.frontend.model;

import java.time.Instant;
import java.util.List;

public interface AboutEventHandler extends EventHandler {

    String getApplicationName();

    List<String> getDevelopers();

    String getClientVersion();

    Instant getClientBuildDate();

    String getBackendVersion();

    Instant getBackendBuildDate();

}
