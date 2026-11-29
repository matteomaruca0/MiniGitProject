package ch.supsi.minigit.backend.business.interpreter;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The synopses of the commands of the GUI command line and of the CLI, as written in the requirements.
 * <p>
 * A command can have more than one synopsis (e.g. {@code checkout BRANCH} and {@code checkout -b BRANCH}):
 * the parser picks the one followed by the command line.
 * The commands are the same for both clients, except the ones {@link #isCliOnly() for the CLI only}: the menu of the CLI,
 * which has neither a menu bar nor a tool bar. The GUI command line offers only the filesystem and VCS commands (and clear):
 * help, about, preferences and quit are in its menu bar.
 */
public enum CommandSynopsis {

    // FILESYSTEM
    TOUCH("touch", "FILE..."),
    RM("rm", "FILE..."),
    // the requirements give ls [-l] FILE..., but without files it lists all of them, like in a terminal
    LS("ls", "[FILE...]", Flag.optional("-l")),
    // not in the requirements: the CLI shows the content of a file like the text editor of the GUI
    CAT("cat", "FILE..."),

    // VCS
    COMMIT("commit", "FILE...", Flag.of("-m", "\"message\"")),
    BRANCH_LIST("branch", null, Flag.of("-l")),
    BRANCH_STATUS("branch", null, Flag.of("-s")),
    BRANCH_DELETE("branch", "BRANCH", Flag.of("-d")),
    CHECKOUT("checkout", "BRANCH"),
    CHECKOUT_NEW_BRANCH("checkout", "BRANCH", Flag.of("-b")),
    MERGE("merge", "BRANCH"),

    // GENERAL PURPOSE
    CLEAR("clear", null),

    // CLI ONLY: the menu of the CLI, not in the requirements, printed when it starts; the GUI does the same with its menu bar.
    // n, o, s and sa do what the file menu of the GUI does; the client asks the name/path of the repository (Q&A 8)
    NEW_REPOSITORY("n", null, true),
    OPEN_REPOSITORY("o", null, true),
    SAVE_REPOSITORY("s", null, true),
    SAVE_REPOSITORY_AS("sa", null, true),
    // preferences, help, about and quit
    PREFERENCES("p", null, true),
    HELP("h", null, true),
    ABOUT("a", null, true),
    QUIT("q", null, true);

    private static final String VARIADIC = "...";

    private static final String OPTIONAL_PREFIX = "[";

    private final String command;

    // the name of the arguments, null if there are none: NAME... stands for one or more arguments, NAME for exactly one,
    // [NAME...] for zero or more
    private final String arguments;

    private final List<Flag> flags;

    // true if the GUI command line does not offer the command: the GUI does the same with its menu bar
    private final boolean cliOnly;

    CommandSynopsis(String command, String arguments, Flag... flags) {
        this.command = command;
        this.arguments = arguments;
        this.flags = List.of(flags);
        this.cliOnly = false;
    }

    CommandSynopsis(String command, String arguments, boolean cliOnly) {
        this.command = command;
        this.arguments = arguments;
        this.flags = List.of();
        this.cliOnly = cliOnly;
    }

    // the synopses of the given command in the order of the requirements, none if the command does not exist
    public static List<CommandSynopsis> of(String command) {
        return Arrays.stream(values())
                .filter(synopsis -> synopsis.command.equals(command))
                .toList();
    }

    public String getCommand() {
        return this.command;
    }

    public List<Flag> getFlags() {
        return this.flags;
    }

    public Optional<Flag> getFlag(String name) {
        return this.flags.stream()
                .filter(flag -> flag.name().equals(name))
                .findFirst();
    }

    // the requirements leave ls to the CLI, but the GUI command line offers it too: only the menu of the CLI is for the CLI only
    public boolean isCliOnly() {
        return this.cliOnly;
    }

    // the key of the description shown by help, e.g. help.checkout.new.branch for checkout -b BRANCH
    public String getDescriptionKey() {
        return "help." + this.name().toLowerCase().replace('_', '.');
    }

    public boolean acceptsArguments(int count) {
        if (this.arguments == null) {
            return count == 0;
        }

        if (this.arguments.startsWith(OPTIONAL_PREFIX)) {
            return true;
        }

        return this.arguments.endsWith(VARIADIC) ? count >= 1 : count == 1;
    }

    // the synopsis as written in the requirements, e.g. commit -m "message" FILE...
    @Override
    public String toString() {
        StringBuilder synopsis = new StringBuilder(this.command);
        this.flags.forEach(flag -> synopsis.append(' ').append(flag));
        if (this.arguments != null) {
            synopsis.append(' ').append(this.arguments);
        }

        return synopsis.toString();
    }

    /**
     * A flag of a synopsis.
     *
     * @param name     the flag as it is typed, e.g. {@code -m}
     * @param value    the name of the value that follows the flag, e.g. {@code "message"}; null if the flag has no value
     * @param required false if the flag can be left out, e.g. {@code [-l]}
     */
    public record Flag(String name, String value, boolean required) {

        static Flag of(String name) {
            return new Flag(name, null, true);
        }

        static Flag of(String name, String value) {
            return new Flag(name, value, true);
        }

        static Flag optional(String name) {
            return new Flag(name, null, false);
        }

        public boolean hasValue() {
            return this.value != null;
        }

        @Override
        public String toString() {
            String flag = this.hasValue() ? this.name + " " + this.value : this.name;
            return this.required ? flag : "[" + flag + "]";
        }
    }
}
