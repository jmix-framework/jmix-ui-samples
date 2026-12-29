package io.jmix.uisamples.view.flowui.aichat.chat.assistantcomponentrenderer;

import io.jmix.aichat.data.SimpleAiChatMessage;
import io.jmix.aichat.entity.AiMessageRole;

import java.io.Serializable;
import java.util.List;

public class SourcedChatMessage extends SimpleAiChatMessage {

    private final List<Source> sources;

    public SourcedChatMessage(AiMessageRole role, String content, List<Source> sources) {
        super(role, content);
        this.sources = List.copyOf(sources);
    }

    public List<Source> getSources() {
        return sources;
    }

    public record Source(String title, String url) implements Serializable {
    }
}
