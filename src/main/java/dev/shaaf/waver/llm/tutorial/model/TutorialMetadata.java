package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;

/**
 * Metadata information for a generated tutorial including descriptive and organizational fields.
 *
 * @param title the main title of the tutorial
 * @param description a brief description of what the tutorial covers
 * @param repo the repository URL or name
 * @param author the author or owner of the project
 * @param language the primary programming language
 * @param tags list of relevant tags or keywords
 * @param difficulty the difficulty level (e.g., "Beginner", "Intermediate", "Advanced")
 * @param estimatedTime estimated completion time
 * @param prerequisites list of required knowledge or setup steps
 * @param lastUpdated timestamp when the tutorial was generated
 */
public record TutorialMetadata(
        String title,
        String description,
        String repo,
        String author,
        String language,
        List<String> tags,
        String difficulty,
        String estimatedTime,
        List<String> prerequisites,
        String lastUpdated
) {

    /**
     * Creates a new TutorialMetadata with updated repository owner.
     *
     * @param repoOwner the new repository owner/author
     * @return a new TutorialMetadata with the updated author field
     */
    public TutorialMetadata withRepoOwner(String repoOwner) {
        return new TutorialMetadata(title, description, repo, repoOwner, language, tags, difficulty, estimatedTime, prerequisites, lastUpdated);
    }
}