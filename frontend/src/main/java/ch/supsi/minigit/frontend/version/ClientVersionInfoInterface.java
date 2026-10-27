package ch.supsi.minigit.frontend.version;

import java.time.Instant;

// the version of the client: the backend cannot read it, because it is in the resources of the frontend jar
public interface ClientVersionInfoInterface {

    String getVersion();

    // the moment of the build, shown with the date format of the language
    Instant getBuildDate();

}
