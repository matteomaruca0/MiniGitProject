package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface FeedbackEventHandler extends EventHandler {

    // the messages for the user feedback area, in the order they were produced
    List<String> getFeedbackMessages();

}
