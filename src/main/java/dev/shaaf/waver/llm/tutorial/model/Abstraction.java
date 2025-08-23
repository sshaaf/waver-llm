package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;

public record Abstraction (String name, String description, List<String> relevantFiles){}

