package ch.supsi.minigit.frontend.view;


import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;

import java.util.HashMap;

public interface ControlledView extends DataView {

    void initialize(HashMap<String, Command> commands, MiniGitEventHandler model);

}
