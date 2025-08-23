package dev.shaaf.waver.llm.tutorial.prompt;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.shaaf.waver.llm.tutorial.model.AbstractionList;

/**
 * AI service interface for analyzing code and identifying core abstractions.
 * Uses LangChain4j to interact with LLMs for code analysis.
 */
public interface AbstractionAnalyzer {
    @SystemMessage("""
        For the project `{projectName}`:
        Analyze the Java codebase given.
        You are a senior software architect. Analyze the provided codebase.
        Identify the core abstractions (main concepts, classes, or modules).
        For each abstraction, provide:
                1. A concise `name`.
                2. A beginner-friendly `description` explaining what it is with a simple analogy and its purpose, in around 300 words{desc_lang_hint}.
                3. A list of file paths where it is primarily defined or used.
        Respond with a JSON object containing a single key "abstractions".
    """)
    @UserMessage("""
        Analyze the following files:
        ---
        {{codebase}}
    """)
    /**
     * Analyzes the provided codebase to identify core abstractions and concepts.
     *
     * @param codebase the source code content to analyze
     * @param projecName the name of the project being analyzed
     * @return a list of identified abstractions with descriptions and file locations
     */
    AbstractionList identifyAbstractions(@V("codebase") String codebase, @V("projectName") String projecName);
}