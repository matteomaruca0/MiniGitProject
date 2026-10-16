package ch.supsi.minigit.backend.business.interpreter;

/**
 * The client a command line comes from: the command line of the GUI or the CLI.
 * Both use the same commands, except the ones {@link CommandSynopsis#isCliOnly() for the CLI only}.
 */
public enum Client {

    GUI,
    CLI;

    // ls is not offered by the GUI: it already provides a file manager
    public boolean offers(CommandSynopsis synopsis) {
        return this == CLI || !synopsis.isCliOnly();
    }
}
