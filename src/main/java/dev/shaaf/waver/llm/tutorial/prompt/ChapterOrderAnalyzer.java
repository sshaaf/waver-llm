package dev.shaaf.waver.llm.tutorial.prompt;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.shaaf.waver.llm.tutorial.model.ChapterList;

/**
 * AI service interface for determining the optimal order of tutorial chapters.
 * Uses pedagogical principles to organize abstractions into a logical learning sequence.
 */
public interface ChapterOrderAnalyzer {
    @SystemMessage("""
        You are a technical writer planning a tutorial. Given a list of topics (abstractions),
        determine the best order to teach them to a beginner.
        Start with foundational concepts and build up to more complex or specific ones.
        Respond with a JSON object containing a single key "chapters".
    """)
    @UserMessage("Abstractions: {{it}}")
    /**
     * Determines the best pedagogical order for presenting abstractions in a tutorial.
     *
     * @param abstractions comma-separated list of abstraction names
     * @return ordered list of chapters for the tutorial
     */
    ChapterList determineChapterOrder(String abstractions);
}