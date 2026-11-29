package ch.supsi.minigit.frontend.model;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

// the commands of the client (clear, preferences, help, about, quit, and the repository lifecycle of the menu of the CLI):
// the backend answers them with a single keyword, the views do the action with the Command mapped to it
public enum CommandAction {
    CLEAR_OUTPUT("clear"),
    OPEN_PREFERENCES("get.preferences"),
    OPEN_HELP("get.help"),
    OPEN_ABOUT("get.about"),
    QUIT("quit"),
    // CLI only: the GUI does them with its menu bar
    NEW_REPOSITORY("new.repository"),
    OPEN_REPOSITORY("open.repository"),
    SAVE_REPOSITORY("save.repository"),
    SAVE_REPOSITORY_AS("save.repository.as");

    private static final Map<String, CommandAction> BY_KEYWORD = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(action -> action.keyword, Function.identity()));

    private final String keyword;

    CommandAction(String keyword) {
        this.keyword = keyword;
    }

    // the action of the keyword of the backend, empty for the output of any other command
    public static Optional<CommandAction> fromKeyword(String keyword) {
        return Optional.ofNullable(BY_KEYWORD.get(keyword));
    }
}
