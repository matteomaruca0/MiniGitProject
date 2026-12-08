package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface FeedbackEventHandler extends EventHandler {

    List<String> getFeedbackMessages();

}
