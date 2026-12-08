package ch.supsi.minigit.backend.business.interpreter;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum CommandSynopsis {

    TOUCH("touch", "FILE..."),
    RM("rm", "FILE..."),
    LS("ls", "[FILE...]", Flag.optional("-l")),
    CAT("cat", "FILE..."),

    COMMIT("commit", "FILE...", Flag.of("-m", "\"message\"")),
    BRANCH_LIST("branch", null, Flag.of("-l")),
    BRANCH_STATUS("branch", null, Flag.of("-s")),
    BRANCH_DELETE("branch", "BRANCH", Flag.of("-d")),
    CHECKOUT("checkout", "BRANCH"),
    CHECKOUT_NEW_BRANCH("checkout", "BRANCH", Flag.of("-b")),
    MERGE("merge", "BRANCH"),

    CLEAR("clear", null),
    HELP("help", null);

    private static final String VARIADIC = "...";

    private static final String OPTIONAL_PREFIX = "[";

    private final String command;

    private final String arguments;

    private final List<Flag> flags;

    CommandSynopsis(String command, String arguments, Flag... flags) {
        this.command = command;
        this.arguments = arguments;
        this.flags = List.of(flags);
    }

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

    @Override
    public String toString() {
        StringBuilder synopsis = new StringBuilder(this.command);
        this.flags.forEach(flag -> synopsis.append(' ').append(flag));
        if (this.arguments != null) {
            synopsis.append(' ').append(this.arguments);
        }

        return synopsis.toString();
    }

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
