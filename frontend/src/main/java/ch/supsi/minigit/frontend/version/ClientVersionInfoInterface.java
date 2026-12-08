package ch.supsi.minigit.frontend.version;

import java.time.Instant;

public interface ClientVersionInfoInterface {

    String getVersion();

    Instant getBuildDate();

}
