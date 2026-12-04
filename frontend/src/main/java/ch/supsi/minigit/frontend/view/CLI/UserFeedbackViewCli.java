package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.event.FeedbackAddEvent;
import ch.supsi.minigit.frontend.model.FeedbackEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.view.UncontrolledView;
import com.google.inject.Inject;

import java.util.List;

public class UserFeedbackViewCli implements UncontrolledView {

    private final CliConsoleInterface console;

    // the single console of the CLI (see CliDiModule): the tests use their own console
    @Inject
    protected UserFeedbackViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(MiniGitEventHandler model) {}

    public void onNewFeedbackMessage(FeedbackAddEvent event){
        List<String> feedbackMessages = event.getFeedbackMessages();

        if (!feedbackMessages.isEmpty()) {
            this.console.println(feedbackMessages.getLast());
        }
    }

}
