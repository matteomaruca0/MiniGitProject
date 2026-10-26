package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface HelpBusinessInterface {

    /**
     * The help shown by both clients: every command, also the ones for the CLI only (marked as such), one per line:
     * the synopsis (never translated) and its translated description, e.g. {@code touch FILE... -> Add file(s) to the repository}.
     */
    List<String> getHelp();
}
