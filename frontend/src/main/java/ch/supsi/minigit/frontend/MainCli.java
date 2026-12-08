package ch.supsi.minigit.frontend;

import com.google.inject.Guice;

public class MainCli {

    public static void main(String[] args) {
        Guice.createInjector(new CliDiModule()).getInstance(CliApplication.class).start();
    }

}
