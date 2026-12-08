package ch.supsi.minigit.frontend.model;

public interface ApplicationEventHandler extends EventHandler {

    void quit();

    boolean isQuitting();

}
