package ch.supsi.minigit.frontend.model;

// the application itself: whether the user asked to quit it
public interface ApplicationEventHandler extends EventHandler {

    // the user quits the application, after confirming it if there were unsaved changes
    void quit();

    // true once the user quit: the CLI stops reading the command lines, the GUI closes its window
    boolean isQuitting();

}
