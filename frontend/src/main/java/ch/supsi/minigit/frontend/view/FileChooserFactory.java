package ch.supsi.minigit.frontend.view;

public class FileChooserFactory {
    public static FileChooserInterface create(String persistenceMode){
        switch (persistenceMode){
            case "database" -> { return FileChooserDbViewFxml.getInstance(); }
            case "filesystem" -> { return FileChooserFsViewFxml.getInstance(); }
            default -> { return FileChooserDbViewFxml.getInstance(); } //TODO vedere se da cambiare con altro
        }
    }
}