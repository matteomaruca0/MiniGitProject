package ch.supsi.minigit.frontend.view;

import javafx.stage.Window;

public interface DialogFxView extends ControlledFxView {

    // the window the dialog is shown over: it must be set before the dialog is shown for the first time
    void initOwner(Window owner);

    void show();

    void close();

}
