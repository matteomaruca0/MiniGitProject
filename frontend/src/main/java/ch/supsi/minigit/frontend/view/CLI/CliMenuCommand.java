package ch.supsi.minigit.frontend.view.CLI;

import java.util.Arrays;
import java.util.Optional;

public enum CliMenuCommand {
    NEW_REPOSITORY("n", "help.new.repository", "newRepositoryCommand"),
    OPEN_REPOSITORY("o", "help.open.repository", "showOpenRepositoryCommand"),
    SAVE_REPOSITORY("S", "help.save.repository", "saveRepositoryCommand"),
    SAVE_REPOSITORY_AS("sa", "help.save.repository.as", "showSaveRepositoryAsCommand"),
    PREFERENCES("p", "help.preferences", "showPreferencesCommand"),
    HELP("help", "help.help", "showHelpCommand"),
    ABOUT("a", "help.about", "showAboutCommand"),
    CLEAR("clear", "help.clear", "clearCommand"),  //TODO da rivedere
    QUIT("q", "help.quit", "quitCommand");

    private final String key;
    private final String translationCode;
    private final String commandName;

    CliMenuCommand(String key, String translationCode, String commandName) {
        this.key = key;
        this.translationCode = translationCode;
        this.commandName = commandName;
    }

    public static Optional<CliMenuCommand> of(String line) {
        return Arrays.stream(values())
                .filter(command -> command.key.equals(line.trim()))
                .findFirst();
    }

    public String getKey() { return this.key; }
    public String getDescriptionKey() { return this.translationCode; }
    public String getCommandName() { return this.commandName; }
}
