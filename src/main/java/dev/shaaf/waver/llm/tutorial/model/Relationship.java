package dev.shaaf.waver.llm.tutorial.model;

/**
 * Represents a relationship between two code abstractions or components.
 *
 * @param from the source abstraction or component
 * @param to the target abstraction or component
 * @param description a human-readable description of the relationship
 */
public record Relationship(String from, String to, String description){}
