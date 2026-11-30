package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.MiniGitEventHandler;

public interface UncontrolledView extends DataView {

    //TODO change with translationModel
    void initialize(MiniGitEventHandler model);

}
