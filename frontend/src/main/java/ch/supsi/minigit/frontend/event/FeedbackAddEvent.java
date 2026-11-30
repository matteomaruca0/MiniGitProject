package ch.supsi.minigit.frontend.event;

import java.util.List;

public class FeedbackAddEvent extends AbstractEvent{
    private final List<String> feedbackMessages;

    public FeedbackAddEvent(List<String> feedbackMessages) {
        this.feedbackMessages = feedbackMessages;
    }

    public List<String> getFeedbackMessages() {
        return feedbackMessages;
    }
}
