package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import com.google.inject.Inject;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class CommandHandler implements CommandBusinessInterface {

    private final CommandParserInterface parser;
    private final CommandRegistryInterface registry;
    private final RepositoryBusinessInterface repositoryModel;
    private final TranslationsBusinessInterface translationsModel;

    @Inject
    protected CommandHandler(CommandParserInterface parser, CommandRegistryInterface registry,
                             RepositoryBusinessInterface repositoryModel, TranslationsBusinessInterface translationsModel) {
        this.parser = parser;
        this.registry = registry;
        this.repositoryModel = repositoryModel;
        this.translationsModel = translationsModel;
    }

    @Override
    public List<String> execute(String commandLine) {
        try {
            Optional<ParsedCommand> parsedCommand = this.parser.parse(commandLine);

            return parsedCommand.isPresent() ?
                    this.execute(parsedCommand.get()) :
                    List.of(translationsModel.translate("command.not.found"));
        } catch (MiniGitException e) {
            return List.of(this.translationsModel.translate(e));
        }
    }

    private List<String> execute(ParsedCommand parsedCommand) {
        InterpreterCommand command = this.registry.get(parsedCommand.synopsis().getCommand()).orElseThrow();

        if (command.requiresRepository() && this.repositoryModel.getCurrentRepository() == null) {
            throw new NoRepositoryOpenException();
        }

        command.validate(parsedCommand);

        return command.execute(parsedCommand);
    }
}
