package ch.supsi.minigit.backend.business.interpreter;

/**
 * The client a command line comes from: the command line of the GUI or the CLI.
 * Both use the same commands, except the ones {@link CommandSynopsis#isCliOnly() for the CLI only}
 * and the ones {@link CommandSynopsis#isGuiOnly() for the GUI only}.
 */
public enum Client {

    GUI,
    CLI;

    // e.g. ls and p are not offered by the GUI, help is not offered by the CLI (it has h)
    public boolean offers(CommandSynopsis synopsis) {
        return this == CLI ? !synopsis.isGuiOnly() : !synopsis.isCliOnly();
    }
}
