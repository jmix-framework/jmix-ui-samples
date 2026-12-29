`assistantComponentRenderer` shows a component at the end of an assistant message, below the answer text and above the message actions. In this example it is a `JmixDetails` with links to the sources of the answer.

The view controller provides the renderer with `@Supply`. The renderer receives an `AiMessageListItem`, and its `getSourceMessage()` method returns the chat message the item was rendered from. The sources are stored in the message itself: the `messageFactory` handler creates messages of the application's own class, `SourcedChatMessage`.

The renderer is called once for each assistant message, after its generation ends. When it returns `null`, the message is shown without a component. Stop the generation to see this: a partial answer has no source message, so no sources appear under it.

This example uses a local stub rather than a real model, so every answer gets the same two links. Try `code` for an answer they match.
