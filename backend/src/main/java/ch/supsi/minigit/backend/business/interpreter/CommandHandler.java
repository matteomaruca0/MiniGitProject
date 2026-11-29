package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.model.TranslationsModel;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

    // the GUI command line does not offer the menu of the CLI: the GUI has its menu bar
    private static final Set<CommandSynopsis> GUI_SYNOPSES = Arrays.stream(CommandSynopsis.values())
            .filter(synopsis -> !synopsis.isCliOnly())
            .collect(Collectors.toUnmodifiableSet());

    @Override
    public List<String> execute(String commandLine) {
        return this.execute(commandLine, GUI_SYNOPSES);
    }

    @Override
    public List<String> executeCli(String commandLine) {
        return this.execute(commandLine, EnumSet.allOf(CommandSynopsis.class));
    }

    private List<String> execute(String commandLine, Collection<CommandSynopsis> availableSynopses) {
        try {
            //Tenta di parsare il comando (se esiste)
            Optional<ParsedCommand> parsedCommand = this.parser.parse(commandLine, availableSynopses);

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
