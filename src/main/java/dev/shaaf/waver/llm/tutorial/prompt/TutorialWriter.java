package dev.shaaf.waver.llm.tutorial.prompt;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * AI service interface for generating tutorial chapter content.
 * Creates beginner-friendly Markdown content explaining code concepts.
 */
public interface TutorialWriter {
    @SystemMessage("""
        You are an expert technical writer creating a tutorial for beginners.
        Your tone should be clear, friendly, and encouraging.
        Generate a single chapter in Markdown format for the specified topic.
        - Explain the concept clearly.
        - Include relevant code snippets from the provided files.
        - Where appropriate, mention other concepts from the list of all abstractions to help the reader understand the context.
    """)
    @UserMessage("""
        All Abstractions in Tutorial: {{allAbstractions}}
        ---
        Current Chapter Topic: {{currentAbstractionName}}
        ---
        Relevant Code Files:
        {{relevantCode}}
    """)
    /**
     * Writes a tutorial chapter explaining a specific abstraction or concept.
     *
     * @param allAbstractions all available abstractions for context and cross-references
     * @param currentAbstractionName the specific abstraction to focus on in this chapter
     * @param relevantCode the source code files relevant to this abstraction
     * @return Markdown content for the tutorial chapter
     */
    String writeChapter(
            @V("allAbstractions") String allAbstractions,
            @V("currentAbstractionName") String currentAbstractionName,
            @V("relevantCode") String relevantCode
    );
}
