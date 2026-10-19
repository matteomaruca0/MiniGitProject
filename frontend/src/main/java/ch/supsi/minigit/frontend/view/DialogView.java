package ch.supsi.minigit.frontend.view;

// a view shown on request, e.g. the preferences: a dialog in the GUI, questions in the CLI;
// or the help: a dialog in the GUI, lines on the terminal in the CLI
public interface DialogView extends ControlledView {

    void show();

    void close();

}
