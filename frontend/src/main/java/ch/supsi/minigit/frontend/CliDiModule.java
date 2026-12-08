package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.view.CLI.*;
import ch.supsi.minigit.frontend.view.DialogView;
import ch.supsi.minigit.frontend.view.UncontrolledView;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.name.Names;

public class CliDiModule extends AbstractModule {

    @Override
    protected void configure() {
        install(new MainDiModule());

        bind(CliConsole.class).in(Singleton.class);
        bind(CliConsoleInterface.class).to(CliConsole.class);

        bind(TerminalViewCli.class).in(Singleton.class);
        bind(ControlledCliView.class).annotatedWith(Names.named("terminal")).to(TerminalViewCli.class);

        bind(UserFeedbackViewCli.class).in(Singleton.class);
        bind(UncontrolledView.class).annotatedWith(Names.named("userFeedback")).to(UserFeedbackViewCli.class);

        bind(PreferencesViewCli.class).in(Singleton.class);
        bind(DialogView.class).annotatedWith(Names.named("preferences")).to(PreferencesViewCli.class);

        bind(HelpViewCli.class).in(Singleton.class);
        bind(DialogView.class).annotatedWith(Names.named("help")).to(HelpViewCli.class);

        bind(AboutViewCli.class).in(Singleton.class);
        bind(DialogView.class).annotatedWith(Names.named("about")).to(AboutViewCli.class);

        bind(QuitViewCli.class).in(Singleton.class);
        bind(DialogView.class).annotatedWith(Names.named("quit")).to(QuitViewCli.class);

        bind(OpenRepositoryViewCli.class).in(Singleton.class);
        bind(DialogView.class).annotatedWith(Names.named("openRepository")).to(OpenRepositoryViewCli.class);

        bind(SaveRepositoryAsViewCli.class).in(Singleton.class);
        bind(DialogView.class).annotatedWith(Names.named("saveRepositoryAs")).to(SaveRepositoryAsViewCli.class);
    }

}
