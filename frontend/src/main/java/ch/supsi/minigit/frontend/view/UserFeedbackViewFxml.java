package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.FeedbackEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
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

    private FeedbackEventHandler feedbackModel;

    private TranslationsEventHandler translationsModel;

    @FXML
    private ScrollPane userFeedbackBarContainerPane;

    @FXML
    private TextArea userFeedbackBar;

    private UserFeedbackViewFxml() {}

    public static UserFeedbackViewFxml getInstance() {
        if (myself == null) {
            myself = new UserFeedbackViewFxml();

            try {
                URL fxmlUrl = UserFeedbackViewFxml.class.getResource("/userfeedbackbar.fxml");
                if (fxmlUrl != null) {
                    FXMLLoader fxmlLoader = FxmlLoaderFactory.create(fxmlUrl);
                    fxmlLoader.setController(myself);
                    fxmlLoader.load();
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return myself;
    }

    @Override
    public void initialize(AbstractModel model) {
        this.feedbackModel = (FeedbackEventHandler) model;
        this.translationsModel = (TranslationsEventHandler) model;
        this.update();
    }

    @Override
    public Node getNode() {
        return this.userFeedbackBarContainerPane;
    }

    @Override
    public void update() {
        // the feedback area shows all the feedback messages of the model, the placeholder until there is one
        List<String> feedbackMessages = this.feedbackModel.getFeedbackMessages();

        if (feedbackMessages.isEmpty()) {
            this.userFeedbackBar.setText(this.translationsModel.translate("userFeedback.placeholder"));
            return;
        }

        // appendText (unlike setText) also scrolls to the last message
        this.userFeedbackBar.clear();
        this.userFeedbackBar.appendText(String.join("\n", feedbackMessages));
    }

}
