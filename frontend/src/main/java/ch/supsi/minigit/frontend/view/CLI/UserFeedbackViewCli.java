package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.FeedbackEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.view.UncontrolledView;

import java.util.List;

// the feedback of the CLI actions that are not command lines, e.g. saving the preferences
public class UserFeedbackViewCli implements UncontrolledView {

    private static UserFeedbackViewCli myself;

    private final CliConsoleInterface console;

    private FeedbackEventHandler feedbackModel;

    // allows tests to use their own console
    protected UserFeedbackViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    public static UserFeedbackViewCli getInstance() {
        if (myself == null) {
            myself = new UserFeedbackViewCli(CliConsole.getInstance());
        }

        return myself;
    }

    @Override
    public void initialize(MiniGitEventHandler model) {
        this.feedbackModel = model;
    }

    @Override
    public void update() {
        // a terminal cannot be redrawn: the controllers update this view right after an action, so only its message is new
        List<String> feedbackMessages = this.feedbackModel.getFeedbackMessages();

        if (!feedbackMessages.isEmpty()) {
            this.console.println(feedbackMessages.getLast());
        }
    }

}
