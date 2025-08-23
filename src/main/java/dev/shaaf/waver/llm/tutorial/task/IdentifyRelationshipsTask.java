package dev.shaaf.waver.llm.tutorial.task;

import java.util.concurrent.CompletableFuture;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.shaaf.jgraphlet.PipelineContext;
import dev.shaaf.jgraphlet.Task;
import dev.shaaf.jgraphlet.TaskRunException;
import dev.shaaf.waver.llm.tutorial.model.GenerationContext;
import dev.shaaf.waver.llm.tutorial.prompt.RelationshipAnalyzer;

/**
 * JGraphlet pipeline task that analyzes relationships between identified abstractions.
 * Determines how different code concepts interact and depend on each other.
 */
public class IdentifyRelationshipsTask implements Task<GenerationContext, GenerationContext> {

    private final ChatModel model;
    private final String projectName;

    /**
     * Creates a new IdentifyRelationshipsTask with the specified configuration.
     *
     * @param model the LLM to use for relationship analysis
     * @param projectName the name of the project being analyzed
     */
    public IdentifyRelationshipsTask(ChatModel model, String projectName) {
        this.model = model;
        this.projectName = projectName;
    }

    @Override
    public CompletableFuture<GenerationContext> execute(GenerationContext generationContext, PipelineContext context) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                RelationshipAnalyzer analyzer = AiServices.create(RelationshipAnalyzer.class, model);

                return generationContext.withRelationshipAnalysis(
                        analyzer.analyzeRelationships(
                                generationContext.codeAsString(),
                                generationContext.abstractionsAsString(),
                                projectName));
            } catch (Exception e) {
                throw new TaskRunException("Failed to identify relationships", e);
            }
        });
    }

}
