package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.view.DialogView;
import javafx.stage.Window;

public interface DialogFxView extends ControlledFxView, DialogView {

    void initOwner(Window owner);

}
