package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface CommandEventHandler extends EventHandler {

    void executeCommand(String command);

    String getCurrentCommand();

    List<String> getCurrentCommandOutput();

    List<String> getHelp();

}
