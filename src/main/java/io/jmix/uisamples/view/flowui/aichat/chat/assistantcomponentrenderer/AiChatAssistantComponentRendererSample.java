package io.jmix.uisamples.view.flowui.aichat.chat.assistantcomponentrenderer;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ai.provider.LlmProvider;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import io.jmix.aichat.component.messagelist.AiMessageListItem;
import io.jmix.aichat.data.AiChatMessageContext;
import io.jmix.aichat.entity.AiMessageRole;
import io.jmix.flowui.UiComponents;
import io.jmix.flowui.component.details.JmixDetails;
import io.jmix.flowui.view.Install;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Supply;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import io.jmix.uisamples.view.flowui.aichat.chat.assistantcomponentrenderer.SourcedChatMessage.Source;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.publisher.Flux;

import java.util.List;

@ViewController("ai-chat-assistant-component-renderer")
@ViewDescriptor("ai-chat-assistant-component-renderer.xml")
public class AiChatAssistantComponentRendererSample extends StandardView {

    private static final List<Source> ANSWER_SOURCES = List.of(
            new Source("DataManager", "https://docs.jmix.io/jmix/data-access/data-manager.html"),
            new Source("Fetching Data", "https://docs.jmix.io/jmix/data-access/fetching.html"));

    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private ChatClient chatClient;
    @Autowired
    private UiComponents uiComponents;

    @Install(to = "chat", subject = "llmProvider")
    private Flux<String> llmProvider(final LlmProvider.LlmRequest request) {
        return chatClient.prompt()
                .user(request.userMessage())
                .stream()
                .content();
    }

    @Install(to = "chat", subject = "messageFactory")
    private SourcedChatMessage messageFactory(final AiChatMessageContext context) {
        List<Source> sources = context.getRole() == AiMessageRole.ASSISTANT ? ANSWER_SOURCES : List.of();

        return new SourcedChatMessage(context.getRole(), context.getContent(), sources);
    }

    @Supply(to = "chat", subject = "assistantComponentRenderer")
    public ComponentRenderer<Component, AiMessageListItem> assistantComponentRenderer() {
        String summary = messageBundle.getMessage("sources.summary");

        return new ComponentRenderer<>(item -> createSourcesComponent(item, summary));
    }

    @Nullable
    private Component createSourcesComponent(AiMessageListItem item, String summary) {
        SourcedChatMessage message = item.getSourceMessage();

        if (message == null) {
            return null;
        }

        UnorderedList sourceList = new UnorderedList();
        message.getSources().forEach(source ->
                sourceList.add(new ListItem(new Anchor(source.url(), source.title(), AnchorTarget.BLANK))));

        JmixDetails details = uiComponents.create(JmixDetails.class);
        details.setSummaryText(summary);
        details.add(sourceList);

        return details;
    }
}
