package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.frontend.controller.*;
import ch.supsi.minigit.frontend.model.*;
import ch.supsi.minigit.frontend.version.ClientVersionInfo;
import ch.supsi.minigit.frontend.version.ClientVersionInfoInterface;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

// the dependency injection shared by the GUI and the CLI: the backend, the model and the controllers.
// The concrete classes appear only here: everywhere else they are used through their interfaces
public class MainDiModule extends AbstractModule {

    @Override
    protected void configure() {
        // BACKEND: the frontend uses only its facade
        install(new BackendDiModule());

        // MODEL: a single model, seen by every controller and view through the handler it needs
        bind(MiniGitModel.class).in(Singleton.class);
        bind(MiniGitEventHandler.class).to(MiniGitModel.class);
        bind(AboutEventHandler.class).to(MiniGitModel.class);
        bind(ApplicationEventHandler.class).to(MiniGitModel.class);
        bind(BranchEventHandler.class).to(MiniGitModel.class);
        bind(CommandEventHandler.class).to(MiniGitModel.class);
        bind(FeedbackEventHandler.class).to(MiniGitModel.class);
        bind(FileEventHandler.class).to(MiniGitModel.class);
        bind(PreferencesEventHandler.class).to(MiniGitModel.class);
        bind(RepositoryEventHandler.class).to(MiniGitModel.class);
        bind(TranslationsEventHandler.class).to(MiniGitModel.class);

        bind(ClientVersionInfo.class).in(Singleton.class);
        bind(ClientVersionInfoInterface.class).to(ClientVersionInfo.class);

        // CONTROLLERS
        bind(ApplicationController.class).in(Singleton.class);
        bind(ApplicationEventController.class).to(ApplicationController.class);

        bind(CommandExecutionController.class).in(Singleton.class);
        bind(CommandEventController.class).to(CommandExecutionController.class);

        bind(PreferencesController.class).in(Singleton.class);
        bind(PreferencesEventController.class).to(PreferencesController.class);

        bind(RepositoryController.class).in(Singleton.class);
        bind(RepositoryEventController.class).to(RepositoryController.class);

        bind(FileController.class).in(Singleton.class);
        bind(FileEventController.class).to(FileController.class);

        bind(HelpController.class).in(Singleton.class);
        bind(HelpEventController.class).to(HelpController.class);

        bind(AboutController.class).in(Singleton.class);
        bind(AboutEventController.class).to(AboutController.class);

        bind(QuitController.class).in(Singleton.class);
        bind(QuitEventController.class).to(QuitController.class);

        bind(BranchController.class).in(Singleton.class);
        bind(BranchEventController.class).to(BranchController.class);
    }

}
