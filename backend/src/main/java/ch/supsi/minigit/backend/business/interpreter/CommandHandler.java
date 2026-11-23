package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.model.TranslationsModel;

import java.util.List;
import java.util.Optional;

public class CommandHandler implements CommandBusinessInterface {

    private static CommandHandler myself;

    private final CommandParserInterface parser;
    private final CommandRegistryInterface registry;
    //Singleton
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
    public List<String> execute(String commandLine) {
        try {
            //Tenta di parsare il comando (se esiste)
            Optional<ParsedCommand> parsedCommand = this.parser.parse(commandLine);

            // Se va torna il comando parsato altrimenti non fa nulla
            return parsedCommand.isPresent() ?
                    this.execute(parsedCommand.get()) :
                    List.of(translationsModel.translate("command.not.found")); //TODO add to i18n
        } catch (MiniGitException e) {
            // the message is translated, the command names and synopses in it are not
            return List.of(this.translationsModel.translate(e));
        }
    }

    private List<String> execute(ParsedCommand parsedCommand) {
        // the parser knows only the synopses of the registered commands
        InterpreterCommand command = this.registry.get(parsedCommand.synopsis().getCommand()).orElseThrow();

        if (command.requiresRepository() && this.repositoryModel.getCurrentRepository() == null) {
            throw new NoRepositoryOpenException();
        }

        command.validate(parsedCommand);

        return command.execute(parsedCommand);
    }
}
