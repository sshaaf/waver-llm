package dev.shaaf.waver.llm.tutorial.task;

import java.util.concurrent.CompletableFuture;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;

import dev.shaaf.jgraphlet.PipelineContext;
import dev.shaaf.jgraphlet.Task;
import dev.shaaf.jgraphlet.TaskRunException;
import dev.shaaf.waver.llm.tutorial.model.GenerationContext;
import dev.shaaf.waver.llm.tutorial.prompt.ChapterOrderAnalyzer;

/**
 * JGraphlet pipeline task that organizes identified abstractions into tutorial chapters.
 * Uses AI to determine the optimal pedagogical order for presenting concepts.
 */
public class ChapterOrganizerTask implements Task<GenerationContext, GenerationContext> {

    private final ChatModel chatModel;

    /**
     * Creates a new ChapterOrganizerTask with the specified chat model.
     *
     * @param chatModel the LLM to use for determining chapter organization
     */
    public ChapterOrganizerTask(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public CompletableFuture<GenerationContext> execute(GenerationContext generationContext, PipelineContext context) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ChapterOrderAnalyzer analyzer = AiServices.create(ChapterOrderAnalyzer.class, chatModel);
                return generationContext.withChapterList(analyzer.determineChapterOrder(generationContext.abstractionsAsString()));
            } catch (Exception e) {
                e.printStackTrace();
                throw new TaskRunException("Failed to organize chapters", e);
            }
        });
    }
}
