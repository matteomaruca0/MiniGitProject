package ch.supsi.minigit.frontend.view;

public interface ControlledCliView extends ControlledView {

    // reads and executes the command lines of the user, until quit or the end of the input (Ctrl+D)
    void run();

}
