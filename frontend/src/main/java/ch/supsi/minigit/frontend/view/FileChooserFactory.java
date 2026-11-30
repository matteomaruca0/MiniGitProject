package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.view.GUI.FileChooserDbViewFxml;
import ch.supsi.minigit.frontend.view.GUI.FileChooserFsViewFxml;
import ch.supsi.minigit.frontend.view.GUI.FileChooserInterface;

public class FileChooserFactory {
    public static FileChooserInterface create(String persistenceMode){
        switch (persistenceMode){
            case "database" -> { return FileChooserDbViewFxml.getInstance(); }
            case "filesystem" -> { return FileChooserFsViewFxml.getInstance(); }
            default -> { return FileChooserDbViewFxml.getInstance(); } //TODO vedere se da cambiare con altro
        }
    }
}