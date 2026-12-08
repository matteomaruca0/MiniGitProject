package ch.supsi.minigit.frontend.model;

import java.util.ResourceBundle;

public interface TranslationsEventHandler extends EventHandler {

    String translate(String key, Object... arguments);

    ResourceBundle getResourceBundle();

}
