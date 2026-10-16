package ch.supsi.minigit.frontend.view;

// a view that asks something to the user, e.g. the preferences: a dialog in the GUI, questions in the CLI
public interface DialogView extends ControlledView {

    void show();

    void close();

}
