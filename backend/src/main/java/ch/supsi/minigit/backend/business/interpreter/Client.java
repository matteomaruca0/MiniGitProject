package ch.supsi.minigit.backend.business.interpreter;

/**
 * The client a command line comes from: the command line of the GUI or the CLI.
 * Both use the same commands, except the ones {@link CommandSynopsis#isCliOnly() for the CLI only} (none at the moment).
 */
public enum Client {

    GUI,
    CLI;

    // the CLI offers every command, the GUI every command not for the CLI only
    public boolean offers(CommandSynopsis synopsis) {
        return this == CLI || !synopsis.isCliOnly();
    }
}
