package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.view.GUI.*;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;

public class GuiDiModule extends AbstractModule {

    @Override
    protected void configure() {
        install(new MainDiModule());

        bind(MenuBarViewFxml.class).in(Singleton.class);
        bind(ControlledFxView.class).annotatedWith(Names.named("menuBar")).to(MenuBarViewFxml.class);

        bind(ToolBarViewFxml.class).in(Singleton.class);
        bind(ControlledFxView.class).annotatedWith(Names.named("toolBar")).to(ToolBarViewFxml.class);

        bind(CommandLineViewFxml.class).in(Singleton.class);
        bind(ControlledFxView.class).annotatedWith(Names.named("commandLine")).to(CommandLineViewFxml.class);

        bind(CurrentBranchViewFxml.class).in(Singleton.class);
        bind(UncontrolledFxView.class).annotatedWith(Names.named("currentBranch")).to(CurrentBranchViewFxml.class);

        bind(FileManagerViewFxml.class).in(Singleton.class);
        bind(ControlledFxView.class).annotatedWith(Names.named("fileManager")).to(FileManagerViewFxml.class);

        bind(CurrentFileViewFxml.class).in(Singleton.class);
        bind(UncontrolledFxView.class).annotatedWith(Names.named("currentFile")).to(CurrentFileViewFxml.class);

        bind(TextEditorViewFxml.class).in(Singleton.class);
        bind(ControlledFxView.class).annotatedWith(Names.named("textEditor")).to(TextEditorViewFxml.class);

        bind(UserFeedbackViewFxml.class).in(Singleton.class);
        bind(UncontrolledFxView.class).annotatedWith(Names.named("userFeedback")).to(UserFeedbackViewFxml.class);

        bind(PreferencesViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("preferences")).to(PreferencesViewFxml.class);

        bind(HelpViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("help")).to(HelpViewFxml.class);

        bind(AboutViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("about")).to(AboutViewFxml.class);

        bind(QuitViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("quit")).to(QuitViewFxml.class);

        bind(NewFileViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("newFile")).to(NewFileViewFxml.class);

        bind(UnsavedFileViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("unsavedFile")).to(UnsavedFileViewFxml.class);

        bind(DeleteFileViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("deleteFile")).to(DeleteFileViewFxml.class);

        bind(NewBranchViewFxml.class).in(Singleton.class);
        bind(DialogFxView.class).annotatedWith(Names.named("newBranch")).to(NewBranchViewFxml.class);
    }

    @Provides
    @Singleton
    @Named("fileChooser")
    DialogFxView provideFileChooserView(MiniGitEventHandler model,
                                        Provider<FileChooserDbViewFxml> databaseView,
                                        Provider<FileChooserFsViewFxml> fileSystemView) {
        return "filesystem".equals(model.getPersistence()) ? fileSystemView.get() : databaseView.get();
    }

    @Provides
    @Singleton
    @Named("saveRepositoryAs")
    DialogFxView provideSaveRepositoryAsView(MiniGitEventHandler model,
                                             Provider<SavRepositoryAsDbViewFxml> databaseView,
                                             Provider<SaveRepositoryAsFsViewFxml> fileSystemView) {
        return "filesystem".equals(model.getPersistence()) ? fileSystemView.get() : databaseView.get();
    }

}
