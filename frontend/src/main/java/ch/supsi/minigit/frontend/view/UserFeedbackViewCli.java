package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.FeedbackEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import com.google.inject.Inject;

import java.util.List;

// the feedback of the CLI actions that are not command lines, e.g. saving the preferences
public class UserFeedbackViewCli implements UncontrolledView {

    private final CliConsoleInterface console;

    private FeedbackEventHandler feedbackModel;

    // the single console of the CLI (see CliDiModule): the tests use their own console
    @Inject
    protected UserFeedbackViewCli(CliConsoleInterface console) {
        this.console = console;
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
