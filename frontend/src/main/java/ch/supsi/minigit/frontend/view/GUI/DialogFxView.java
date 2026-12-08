package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.view.DialogView;
import javafx.stage.Window;

public interface DialogFxView extends ControlledFxView, DialogView {

    // the window the dialog is shown over: it must be set before the dialog is shown for the first time
    void initOwner(Window owner);

}
