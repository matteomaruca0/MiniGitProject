package ch.supsi.minigit.frontend.model;

public interface ApplicationEventHandler extends EventHandler {

    boolean save();

    boolean isOpenRepo();

    String getNameRepo();

    // add all the relevant missing behaviours
    // ...

}
