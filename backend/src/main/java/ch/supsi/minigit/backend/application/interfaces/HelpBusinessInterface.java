package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface HelpBusinessInterface {

    /**
     * The help shown by both clients: every command, also the ones for the CLI only (marked as such), one per line:
     * the synopsis (never translated) and its translated description, e.g. {@code touch FILE... -> Add file(s) to the repository}.
     */
    List<String> getHelp();

    /**
     * The menu printed when the CLI starts: the commands for the CLI only (e.g. {@code n -> Create a new repository}),
     * one per line as in {@link #getHelp()}, without the CLI only mark.
     */
    List<String> getCliMenu();

    /**
     * The commands that work on the open repository and are offered by both clients (e.g. touch, commit, checkout),
     * one per line as in {@link #getHelp()}: the CLI prints them once a repository is open.
     */
    List<String> getRepositoryHelp();
}
