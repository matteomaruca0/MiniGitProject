package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.business.entity.Repository;

public interface ApplicationEventHandler extends EventHandler {

    boolean save();

    boolean isOpenRepo();

    // add all the relevant missing behaviours
    // ...

}
