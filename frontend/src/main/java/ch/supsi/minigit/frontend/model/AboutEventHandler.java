package ch.supsi.minigit.frontend.model;

import java.time.Instant;
import java.util.List;

// the application info of the about: name, developers, client and backend version with their build date;
// the build dates are shown with translate, which formats them with the date format of the language
public interface AboutEventHandler extends EventHandler {

    String getApplicationName();

    List<String> getDevelopers();

    String getClientVersion();

    Instant getClientBuildDate();

    String getBackendVersion();

    Instant getBackendBuildDate();

}
