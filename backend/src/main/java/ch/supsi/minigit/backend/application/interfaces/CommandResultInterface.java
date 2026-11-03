package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface CommandResultInterface {

    CommandAction action();

    // the lines to show, already translated: none after a successful command
    List<String> output();
}
