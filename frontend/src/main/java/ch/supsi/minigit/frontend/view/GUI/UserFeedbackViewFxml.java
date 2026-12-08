package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.event.FeedbackAddEvent;
import ch.supsi.minigit.frontend.model.FeedbackEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class UserFeedbackViewFxml implements UncontrolledFxView {

    private static UserFeedbackViewFxml myself;

    private TranslationsEventHandler translationsModel;

    @FXML
    private ScrollPane userFeedbackBarContainerPane;

    @FXML
    private TextArea userFeedbackBar;

    // the FXML is loaded with the translations of the language in the preferences, so that it can use %key texts
    @Inject
    protected UserFeedbackViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = UserFeedbackViewFxml.class.getResource("/userfeedbackbar.fxml");
            if (fxmlUrl != null) {
                FXMLLoader fxmlLoader = FxmlLoaderFactory.create(fxmlUrl, translations);
                fxmlLoader.setController(this);
                fxmlLoader.load();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void initialize(MiniGitEventHandler model) {
        this.translationsModel = model;
        this.userFeedbackBar.setText(this.translationsModel.translate("userFeedback.placeholder")+"\n");
    }

    @Override
    public Node getNode() {
        return this.userFeedbackBarContainerPane;
    }

    public void onNewFeedbackMessage(FeedbackAddEvent event){
        List<String> feedbackMessages = event.getFeedbackMessages();

        if (feedbackMessages.isEmpty()) {
            this.userFeedbackBar.setText(this.translationsModel.translate("userFeedback.placeholder")+"\n");
            return;
        }

        // appendText (unlike setText) also scrolls to the last message
        //this.userFeedbackBar.clear();
        //this.userFeedbackBar.appendText(String.join("\n", feedbackMessages));
        feedbackMessages.forEach(string -> this.userFeedbackBar.appendText(string+"\n"));
    }

}
