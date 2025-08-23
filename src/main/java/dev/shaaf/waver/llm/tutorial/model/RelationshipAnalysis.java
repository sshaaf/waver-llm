package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;

public record RelationshipAnalysis(String summary, List<Relationship> relationships){}