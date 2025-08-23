package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;

/**
 * Complete analysis of relationships between code abstractions in a project.
 *
 * @param summary an overall description of how the components relate
 * @param relationships the list of specific relationships between abstractions
 */
public record RelationshipAnalysis(String summary, List<Relationship> relationships){}