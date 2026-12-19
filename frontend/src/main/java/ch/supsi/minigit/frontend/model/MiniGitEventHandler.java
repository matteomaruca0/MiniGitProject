package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.observer.IObservable;

public interface MiniGitEventHandler extends AboutEventHandler, ApplicationEventHandler, CommandEventHandler, FeedbackEventHandler,
        FileEventHandler, PreferencesEventHandler, RepositoryEventHandler, TranslationsEventHandler, BranchEventHandler, IObservable {

    void showPreferencesLoadingFeedback();
}
