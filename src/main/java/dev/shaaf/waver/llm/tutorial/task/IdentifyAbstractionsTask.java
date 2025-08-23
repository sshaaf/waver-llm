package dev.shaaf.waver.llm.tutorial.task;

import java.util.concurrent.CompletableFuture;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.shaaf.jgraphlet.PipelineContext;
import dev.shaaf.jgraphlet.Task;
import dev.shaaf.jgraphlet.TaskRunException;
import dev.shaaf.waver.llm.tutorial.model.GenerationContext;
import dev.shaaf.waver.llm.tutorial.prompt.AbstractionAnalyzer;

/**
 * JGraphlet pipeline task that identifies core abstractions and concepts in code.
 * Uses AI analysis to extract key programming concepts that should be explained in tutorials.
 */
public class IdentifyAbstractionsTask implements Task<GenerationContext, GenerationContext> {

    private final ChatModel chatModel;
    private final String projectName;

    /**
     * Creates a new IdentifyAbstractionsTask with the specified configuration.
     *
     * @param chatModel the LLM to use for abstraction analysis
     * @param projectName the name of the project being analyzed
     */
    public IdentifyAbstractionsTask(ChatModel chatModel, String projectName) {
        this.chatModel = chatModel;
        this.projectName = projectName;
    }

    @Override
    public CompletableFuture<GenerationContext> execute(GenerationContext generationContext, PipelineContext context) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                AbstractionAnalyzer analyzer = AiServices.create(AbstractionAnalyzer.class, chatModel);
                return generationContext.withAbstractions(analyzer.identifyAbstractions(generationContext.codeAsString(), projectName));
            } catch (Exception e) {
                throw new TaskRunException("Failed to identify abstractions", e);
            }
        });
    }

}

