package ch.supsi.minigit.backend.application.dto;

import java.util.List;

public record FeedbackDTO(List<String> messages, FeedbackType feedbackType) {
    public FeedbackDTO { messages = List.copyOf(messages); }
}
