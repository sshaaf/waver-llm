package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;

/**
 * Represents a core concept identified in the codebase with a description and relevant files.
 */
public record Abstraction (String name, String description, List<String> relevantFiles){}

