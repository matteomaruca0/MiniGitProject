package ch.supsi.minigit.frontend.view;

import java.util.function.Consumer;

public interface CommitMessageView extends DialogFxView {

    void show(Consumer<String> onCommit);
}
