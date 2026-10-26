package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.model.TranslationsModel;

import java.util.Optional;

/**
 * The single handler of the command lines of the GUI command line and of the CLI.
 */
public class CommandHandler implements CommandBusinessInterface {

    private static CommandHandler myself;

    private final CommandParserInterface parser;
    private final CommandRegistryInterface registry;
    private final RepositoryBusinessInterface repositoryModel;
    private final TranslationsBusinessInterface translationsModel;

    protected CommandHandler(CommandParserInterface parser, CommandRegistryInterface registry,
                             RepositoryBusinessInterface repositoryModel, TranslationsBusinessInterface translationsModel) {
        this.parser = parser;
        this.registry = registry;
        this.repositoryModel = repositoryModel;
        this.translationsModel = translationsModel;
    }

    public static CommandHandler getInstance() {
        if (myself == null) {
            myself = new CommandHandler(CommandParser.getInstance(), CommandRegistry.getInstance(),
                    RepositoryModel.getInstance(), TranslationsModel.getInstance());
        }

        return myself;
    }

    @Override
    public CommandResult execute(String commandLine, Client client) {
        try {
            // the commands the client does not offer are not found, like the unknown ones
            Optional<ParsedCommand> parsedCommand = this.parser.parse(commandLine, this.registry.getSynopses(client));

            // a blank command line does nothing, like in a terminal
            return parsedCommand.isPresent() ? this.execute(parsedCommand.get(), client) : CommandResult.none();
        } catch (MiniGitException e) {
            // the message is translated, the command names and synopses in it are not
            return CommandResult.of(this.translationsModel.translate(e));
        }
    }

    private CommandResult execute(ParsedCommand parsedCommand, Client client) {
        // the parser knows only the synopses of the registered commands
        InterpreterCommand command = this.registry.get(parsedCommand.synopsis().getCommand()).orElseThrow();

        if (command.requiresRepository() && this.repositoryModel.getCurrentRepository() == null) {
            throw new NoRepositoryOpenException();
        }

        command.validate(parsedCommand);

        return command.execute(parsedCommand, client);
    }
}
