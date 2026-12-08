package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.observer.IObservable;

// all the event handlers of the model, as the applications give it to the views:
// every view keeps only the handlers it uses (e.g. the user feedback view only the FeedbackEventHandler), without casts
public interface MiniGitEventHandler extends AboutEventHandler, ApplicationEventHandler, CommandEventHandler, FeedbackEventHandler,
        FileEventHandler, PreferencesEventHandler, RepositoryEventHandler, TranslationsEventHandler, BranchEventHandler, IObservable {
}
