package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.application.controller.*;
import ch.supsi.minigit.backend.application.interfaces.*;
import ch.supsi.minigit.backend.business.interfaces.PreferencesDataAccessInterface;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;
import ch.supsi.minigit.backend.business.interfaces.VersionDataAccessInterface;
import ch.supsi.minigit.backend.business.interpreter.*;
import ch.supsi.minigit.backend.business.interpreter.command.*;
import ch.supsi.minigit.backend.business.model.*;
import ch.supsi.minigit.backend.business.service.BranchService;
import ch.supsi.minigit.backend.business.service.FileService;
import ch.supsi.minigit.backend.business.service.RepositoryService;
import ch.supsi.minigit.backend.dataaccess.RepositoryDbDataAccess;
import ch.supsi.minigit.backend.dataaccess.RepositoryFsDataAccess;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import ch.supsi.minigit.backend.dataaccess.properties.PreferencesPropertiesDataAccess;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import ch.supsi.minigit.backend.dataaccess.properties.VersionPropertiesDataAccess;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;

// the dependency injection of the backend: the only place where its concrete classes are chosen,
// everywhere else they are used through their interfaces. The frontend installs this module in its own.
public class BackendDiModule extends AbstractModule {

    @Override
    protected void configure() {
        // DATA ACCESS
        bind(PreferencesPropertiesDataAccess.class).in(Singleton.class);
        bind(PreferencesDataAccessInterface.class).to(PreferencesPropertiesDataAccess.class);

        bind(TranslationsPropertiesDataAccess.class).in(Singleton.class);
        bind(TranslationsDataAccessInterface.class).to(TranslationsPropertiesDataAccess.class);

        bind(VersionPropertiesDataAccess.class).in(Singleton.class);
        bind(VersionDataAccessInterface.class).to(VersionPropertiesDataAccess.class);

        bind(JpaManager.class).in(Singleton.class);
        bind(RepositoryDao.class).in(Singleton.class);

        // MODELS
        bind(PreferencesModel.class).in(Singleton.class);
        bind(PreferencesBusinessInterface.class).to(PreferencesModel.class);

        bind(TranslationsModel.class).in(Singleton.class);
        bind(TranslationsBusinessInterface.class).to(TranslationsModel.class);

        bind(RepositoryModel.class).in(Singleton.class);
        bind(RepositoryBusinessInterface.class).to(RepositoryModel.class);

        bind(HelpModel.class).in(Singleton.class);
        bind(HelpBusinessInterface.class).to(HelpModel.class);

        bind(VersionModel.class).in(Singleton.class);
        bind(VersionBusinessInterface.class).to(VersionModel.class);

        // SERVICES
        bind(RepositoryService.class).in(Singleton.class);
        bind(RepositoryPersistenceBusinessInterface.class).to(RepositoryService.class);

        bind(FileService.class).in(Singleton.class);
        bind(FileBusinessInterface.class).to(FileService.class);

        bind(BranchService.class).in(Singleton.class);
        bind(BranchBusinessInterface.class).to(BranchService.class);

        // COMMAND INTERPRETER
        bind(CommandParser.class).in(Singleton.class);
        bind(CommandParserInterface.class).to(CommandParser.class);

        bind(CommandRegistry.class).in(Singleton.class);
        bind(CommandRegistryInterface.class).to(CommandRegistry.class);

        bind(CommandHandler.class).in(Singleton.class);
        bind(CommandBusinessInterface.class).to(CommandHandler.class);

        // the commands of the registry, in the order shown by help: the order of the requirements, then the menu of the CLI
        Multibinder<InterpreterCommand> commands = Multibinder.newSetBinder(binder(), InterpreterCommand.class);
        commands.addBinding().to(TouchCommand.class);
        commands.addBinding().to(RmCommand.class);
        commands.addBinding().to(LsCommand.class);
        commands.addBinding().to(CatCommand.class);
        commands.addBinding().to(CommitCommand.class);
        commands.addBinding().to(BranchCommand.class);
        commands.addBinding().to(CheckoutCommand.class);
        commands.addBinding().to(MergeCommand.class);
        commands.addBinding().to(ClearCommand.class);
        // the menu of the CLI, in the order it is printed when the CLI starts: the GUI has its menu bar
        commands.addBinding().to(NewRepositoryCommand.class);
        commands.addBinding().to(OpenRepositoryCommand.class);
        commands.addBinding().to(SaveRepositoryCommand.class);
        commands.addBinding().to(SaveRepositoryAsCommand.class);
        commands.addBinding().to(PreferencesCommand.class);
        commands.addBinding().to(HelpCommand.class);
        commands.addBinding().to(AboutCommand.class);
        commands.addBinding().to(QuitCommand.class);

        // CONTROLLERS
        bind(PreferencesController.class).in(Singleton.class);
        bind(PreferencesControllerInterface.class).to(PreferencesController.class);

        bind(TranslationsController.class).in(Singleton.class);
        bind(TranslationsControllerInterface.class).to(TranslationsController.class);

        bind(RepositoryController.class).in(Singleton.class);
        bind(RepositoryControllerInterface.class).to(RepositoryController.class);

        bind(CommandController.class).in(Singleton.class);
        bind(CommandControllerInterface.class).to(CommandController.class);

        bind(HelpController.class).in(Singleton.class);
        bind(HelpControllerInterface.class).to(HelpController.class);

        bind(VersionController.class).in(Singleton.class);
        bind(VersionControllerInterface.class).to(VersionController.class);

        bind(FileController.class).in(Singleton.class);
        bind(FileControllerInterface.class).to(FileController.class);

        bind(BranchController.class).in(Singleton.class);
        bind(BranchControllerInterface.class).to(BranchController.class);

        // FACADE: the only entry point of the frontend
        bind(MiniGitControllerFacade.class).in(Singleton.class);
        bind(MiniGitControllerFacadeInterface.class).to(MiniGitControllerFacade.class);
    }

    // the repositories are saved with the persistence of the preferences at startup (cold reload):
    // the providers create only the data access that is used, so the database is not touched with the file system
    @Provides
    @Singleton
    RepositoryDataAccessInterface provideRepositoryDataAccess(PreferencesBusinessInterface preferencesModel,
                                                              Provider<RepositoryDbDataAccess> databaseDataAccess,
                                                              Provider<RepositoryFsDataAccess> fileSystemDataAccess) {
        return switch (preferencesModel.getPersistence()) {
            case "database" -> databaseDataAccess.get();
            case "filesystem" -> fileSystemDataAccess.get();
            default -> throw new IllegalArgumentException("Unknown persistence: " + preferencesModel.getPersistence());
        };
    }

}
